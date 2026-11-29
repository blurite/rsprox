package net.rsprox.observer.internal.linux

import net.rsprox.observer.LoginCapture
import net.rsprox.observer.ObservationEvent
import net.rsprox.observer.ObservationOptions
import net.rsprox.observer.ObservationStatus
import net.rsprox.observer.ProcessIdentity
import net.rsprox.observer.TrafficDirection
import net.rsprox.observer.internal.EventMailbox
import net.rsprox.observer.internal.NetworkObserver
import net.rsprox.observer.linux.LinuxProcesses
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.io.IOException
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicBoolean
import net.rsprox.observer.linux.LinuxObservationProtocol as Protocol

/** Only the helper owns ptrace. A closed GUI pipe requests restoration and detach. */
internal class LinuxNetworkObserver(
    private val identity: ProcessIdentity,
    private val reader: LoginCapture,
    private val mailbox: EventMailbox,
    private val options: ObservationOptions,
) : NetworkObserver {
    private val stopping = AtomicBoolean()
    private val commandLock = Any()

    @Volatile private var commands: DataOutputStream? = null
    private val diagnostics = StringBuilder()

    override fun run() {
        val process = LinuxProcesses.inspect(identity.pid.toInt())
        require(process.startedAt == identity.startedAt) { "Client process identity changed." }
        require(reader.networkApi in setOf("classic", "nio")) { "Unsupported Linux socket implementation." }
        val directory = options.dataDirectory.resolve("linux")
        Files.createDirectories(directory)
        val bytes =
            javaClass.getResourceAsStream("/net/rsprox/observer/linux-observer.jar")?.use { it.readAllBytes() }
                ?: throw IOException(
                    "The packaged Linux observer is missing. Rebuild RSProx or reload the Gradle project.",
                )
        val hash = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        val jar = directory.resolve("observer-$hash.jar")
        if (!Files.isRegularFile(jar)) {
            val temporary = Files.createTempFile(directory, ".observer-", ".jar")
            try {
                Files.write(temporary, bytes)
                try {
                    Files.move(temporary, jar, StandardCopyOption.ATOMIC_MOVE)
                } catch (
                    _: FileAlreadyExistsException,
                ) {
                }
            } finally {
                Files.deleteIfExists(temporary)
            }
        }
        if (stopping.get()) return
        val child =
            ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-jar",
                jar.toString(),
                identity.pid.toString(),
                process.startTicks.toString(),
                reader.networkApi,
                options.maximumBufferedBytes.toString(),
            ).start()
        val output = DataOutputStream(BufferedOutputStream(child.outputStream))
        commands = output
        Thread({
            try {
                child.errorStream.reader().use { input ->
                    val buffer = CharArray(1024)
                    while (true) {
                        val length = input.read(buffer)
                        if (length < 0) break
                        synchronized(diagnostics) {
                            diagnostics.appendRange(buffer, 0, length)
                            if (diagnostics.length >
                                MAX_DIAGNOSTIC_CHARACTERS
                            ) {
                                diagnostics.delete(
                                    0,
                                    diagnostics.length - MAX_DIAGNOSTIC_CHARACTERS,
                                )
                            }
                        }
                    }
                }
            } catch (_: IOException) {
            }
        }, "Linux observer diagnostics").apply { isDaemon = true }.start()
        try {
            if (stopping.get()) close()
            DataInputStream(BufferedInputStream(child.inputStream)).use { input ->
                while (true) {
                    val length =
                        try {
                            input.readInt()
                        } catch (error: EOFException) {
                            if (stopping.get()) return
                            throw IOException(
                                "Linux observer exited. ${synchronized(diagnostics) { diagnostics.toString().trim() }}",
                                error,
                            )
                        }
                    require(length in 1..Protocol.MAX_FRAME_BYTES) { "Invalid Linux observation frame." }
                    val frame = ByteArray(length).also(input::readFully)
                    DataInputStream(ByteArrayInputStream(frame)).use { event ->
                        when (event.readUnsignedByte()) {
                            Protocol.READY ->
                                mailbox.publish(
                                    EventMailbox.Item.Status(ObservationStatus.READY, "Waiting for login."),
                                )
                            Protocol.CAPTURE -> {
                                val connection = event.readLong()
                                val snapshot = reader.capture(connection)
                                mailbox.publish(EventMailbox.Item.Event(ObservationEvent.Login(connection, snapshot)))
                                synchronized(commandLock) {
                                    if (stopping.get()) return
                                    output.writeByte(Protocol.CAPTURED)
                                    output.writeLong(connection)
                                    output.flush()
                                }
                            }
                            Protocol.BYTES -> {
                                val connection = event.readLong()
                                val direction =
                                    if (event.readBoolean()) {
                                        TrafficDirection.SERVER_TO_CLIENT
                                    } else {
                                        TrafficDirection.CLIENT_TO_SERVER
                                    }
                                val count = event.readInt()
                                require(count in 1..Protocol.MAX_TRANSFER_BYTES)
                                mailbox.publish(
                                    EventMailbox.Item.Event(
                                        ObservationEvent.Bytes(
                                            connection,
                                            direction,
                                            ByteArray(count).also(event::readFully),
                                        ),
                                    ),
                                )
                            }
                            Protocol.DISCONNECTED ->
                                mailbox.publish(
                                    EventMailbox.Item.Event(ObservationEvent.Disconnected(event.readLong())),
                                )
                            Protocol.STOPPED -> return
                            Protocol.FAILED -> throw IOException(event.readUTF())
                            else -> throw IOException("Unknown Linux observation event.")
                        }
                        require(event.available() == 0) { "Trailing Linux observation data." }
                    }
                }
            }
        } finally {
            close()
            // Never force-kill a ptrace owner: it must restore registers on its own thread.
            child.waitFor(1500, java.util.concurrent.TimeUnit.MILLISECONDS)
            commands = null
        }
    }

    override fun close() {
        stopping.set(true)
        synchronized(commandLock) {
            runCatching { commands?.close() }
        }
    }

    private companion object {
        const val MAX_DIAGNOSTIC_CHARACTERS = 4096
    }
}
