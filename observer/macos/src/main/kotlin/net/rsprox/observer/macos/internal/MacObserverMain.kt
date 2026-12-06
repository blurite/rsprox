package net.rsprox.observer.macos.internal

import net.rsprox.observer.macos.MacCaptureLossException
import net.rsprox.observer.macos.MacPermissionException
import net.rsprox.observer.macos.MacProcesses
import net.rsprox.observer.macos.MacProtocol
import org.newsclub.net.unix.AFUNIXSocket
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit

/** On-demand root-owned service. No command execution, target writes, suspension, or JDK loading. */
public object MacObserverMain {
    private const val MAX_CONNECTIONS = 32
    private const val ACCEPT_TIMEOUT_MILLIS = 1000
    private val idleTimeoutNanos = TimeUnit.SECONDS.toNanos(10)
    private val slots = Semaphore(MAX_CONNECTIONS)

    @JvmStatic
    public fun main(args: Array<String>) {
        require(System.getProperty("os.name").startsWith("Mac") && MacProcesses.uid() == 0)
        if (args.contentEquals(arrayOf("--check"))) {
            AFUNIXSocket.newInstance().close()
            PktapCapture.checkAvailable()
            return
        }
        require(args.isEmpty())
        LaunchdSocket.open().use { server ->
            server.soTimeout = ACCEPT_TIMEOUT_MILLIS
            Runtime.getRuntime().addShutdownHook(Thread { server.close() })
            var idleSince = System.nanoTime()
            while (!server.isClosed) {
                val socket =
                    try {
                        server.accept() as AFUNIXSocket
                    } catch (_: SocketTimeoutException) {
                        val now = System.nanoTime()
                        if (slots.availablePermits() != MAX_CONNECTIONS) {
                            idleSince = now
                        } else if (now - idleSince >= idleTimeoutNanos) {
                            return
                        }
                        continue
                    } catch (error: IOException) {
                        if (server.isClosed) return
                        throw error
                    }
                idleSince = System.nanoTime()
                if (!slots.tryAcquire()) {
                    socket.close()
                    continue
                }
                Thread({
                    try {
                        socket.use(::serve)
                    } finally {
                        slots.release()
                    }
                }, "macOS capture request").apply { isDaemon = true }.start()
            }
        }
    }

    private fun serve(socket: AFUNIXSocket) {
        val output = DataOutputStream(BufferedOutputStream(socket.outputStream))
        var accepted = false
        try {
            socket.soTimeout = 10_000
            val credentials = socket.peerCredentials
            val input = DataInputStream(BufferedInputStream(socket.inputStream))
            require(input.readInt() == MacProtocol.MAGIC && input.readInt() == MacProtocol.VERSION) {
                "Incompatible capture service."
            }
            val role = input.readUnsignedByte()
            val pid = input.readInt()
            val identity = input.readLong()
            val process = MacProcesses.inspect(pid)
            require(process.uid != 0 && process.uid.toLong() == credentials.uid && process.identity == identity) {
                "Only this user's game client can be observed."
            }
            require(MacProcesses.supportsCapture(process)) { "This process is not a supported macOS client." }
            when (role) {
                MacProtocol.MEMORY, MacProtocol.EXECUTABLE_MEMORY ->
                    MachMemory(process).use { memory ->
                        val (base, image) =
                            if (role == MacProtocol.EXECUTABLE_MEMORY) {
                                require(MacProcesses.isNativeOsrs(process) || MacProcesses.isNativeRs3(process)) {
                                    "Executable memory requires a native game client."
                                }
                                memory.executable()
                            } else {
                                memory.jvm()
                            }
                        output.writeByte(MacProtocol.OK)
                        output.writeLong(base)
                        output.writeUTF(image)
                        output.flush()
                        accepted = true
                        socket.soTimeout = 0
                        while (true) {
                            if (input.read() != MacProtocol.READ) return
                            val address = input.readLong()
                            val count = input.readInt()
                            try {
                                val bytes = memory.read(address, count)
                                output.writeByte(MacProtocol.OK)
                                output.write(bytes)
                            } catch (error: IOException) {
                                // The client may replace a memory region between reads.
                                output.writeByte(MacProtocol.FAILED)
                                output.writeUTF(error.message ?: "Client memory changed.")
                            }
                            output.flush()
                        }
                    }
                MacProtocol.CAPTURE -> {
                    output.writeByte(MacProtocol.OK)
                    output.flush()
                    accepted = true
                    val maximum = input.readInt()
                    require(maximum in 1024 * 1024..MacProtocol.MAX_BUFFER)
                    PktapCapture.subscribe(pid, maximum).use { packets ->
                        output.writeByte(MacProtocol.READY)
                        output.flush()
                        socket.soTimeout = 0
                        // A disconnected GUI must immediately release its queue and any blocked writer.
                        Thread({
                            try {
                                input.read()
                            } catch (_: IOException) {
                            } finally {
                                packets.close()
                                socket.close()
                            }
                        }, "macOS capture lifetime").apply { isDaemon = true }.start()
                        while (!socket.isClosed) {
                            val current = runCatching { MacProcesses.inspect(pid) }.getOrNull()
                            if (current == null || !process.sameInstance(current)) {
                                output.writeByte(MacProtocol.STOPPED)
                                output.flush()
                                return
                            }
                            val packet = packets.next()
                            if (packet == null) {
                                output.writeByte(MacProtocol.HEARTBEAT)
                            } else {
                                output.writeByte(MacProtocol.PACKET)
                                for (endpoint in listOf(packet.source, packet.destination)) {
                                    val address = endpoint.address.address
                                    output.writeByte(address.size)
                                    output.write(address)
                                    output.writeShort(endpoint.port)
                                }
                                output.writeInt(packet.sequence.toInt())
                                output.writeByte(packet.flags)
                                output.writeInt(packet.payload.size)
                                output.write(packet.payload)
                            }
                            output.flush()
                        }
                    }
                }
                else -> throw IOException("Invalid capture operation.")
            }
        } catch (_: EOFException) {
        } catch (error: Exception) {
            runCatching {
                output.writeByte(
                    if (error is MacCaptureLossException) {
                        MacProtocol.CAPTURE_LOSS
                    } else if (!accepted &&
                        error is MacPermissionException
                    ) {
                        MacProtocol.PERMISSION
                    } else {
                        MacProtocol.FAILED
                    },
                )
                output.writeUTF(error.message?.take(1024) ?: "macOS capture failed.")
                output.flush()
            }
        }
    }
}
