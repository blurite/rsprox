package net.rsprox.observer.jvm

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import net.rsprox.observer.IsaacSnapshot
import net.rsprox.observer.IsaacState
import net.rsprox.observer.LoginCapture
import net.rsprox.observer.LoginSnapshot
import net.rsprox.observer.ObservationException
import net.rsprox.observer.ObservationFailureKind
import net.rsprox.observer.ObservationStage
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import java.net.InetSocketAddress
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

internal class MemoryReader(
    process: JvmProcess,
    runtime: ReaderRuntime.Environment,
    directory: Path,
) : LoginCapture {
    private val mapper = jacksonObjectMapper()
    private val endpoints = HashMap<Long, InetSocketAddress>()
    private val executor =
        Executors.newSingleThreadExecutor {
            Thread(it, "Observer memory response").apply { isDaemon = true }
        }
    private val helper: Process
    private val input: DataInputStream
    private val output: DataOutputStream
    private val diagnostics = StringBuilder()
    private var preparing = true
    lateinit var plan: ClientPlan
        private set
    override lateinit var networkApi: String
        private set

    override val requiresConnectionAddress: Boolean get() = plan.world == null

    init {
        Files.createDirectories(directory)
        val resource =
            javaClass.getResourceAsStream("/net/rsprox/observer/memory-reader.jar")
                ?: throw IOException(
                    "The packaged memory reader is missing from RSProx's classpath. " +
                        "Rebuild RSProx, or reload the Gradle project when running from an IDE.",
                )
        val bytes = resource.use { it.readAllBytes() }
        val hash =
            MessageDigest
                .getInstance("SHA-256")
                .digest(bytes)
                .joinToString("") { "%02x".format(it) }
        val jar = directory.resolve("reader-$hash.jar")
        if (!Files.isRegularFile(jar)) {
            val temporary = Files.createTempFile(directory, ".reader-", ".jar")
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
        val exports =
            listOf(
                "sun.jvm.hotspot",
                "sun.jvm.hotspot.runtime",
                "sun.jvm.hotspot.oops",
                "sun.jvm.hotspot.classfile",
                "sun.jvm.hotspot.debugger",
            )
        val identity = process.client.identity
        val ticks =
            if (System.getProperty("os.name").startsWith("Mac")) {
                identity.startedAt.epochSecond * 1_000_000 + identity.startedAt.nano / 1000
            } else {
                process.startTicks
                    ?: (
                        (identity.startedAt.epochSecond + 11_644_473_600L) * 10_000_000L +
                            identity.startedAt.nano / 100
                    )
            }
        val command =
            buildList {
                add(runtime.javaExecutable.toString())
                if (runtime.agentOnClasspath) {
                    // Older AdoptOpenJDK JREs can reject the extracted optional module's hash.
                    // SA is a Java library here; its native debugger is never used by our memory backend.
                    addAll(listOf("-cp", "$jar${File.pathSeparator}${runtime.agentJar}"))
                    add("net.rsprox.observer.reader.MemoryReaderMain")
                } else {
                    add("--add-modules=jdk.hotspot.agent")
                    addAll(runtime.agentJar?.let { listOf("--module-path", it.toString()) } ?: emptyList())
                    exports.mapTo(this) { "--add-exports=jdk.hotspot.agent/$it=ALL-UNNAMED" }
                    addAll(listOf("-jar", jar.toString()))
                }
                addAll(
                    listOf(
                        identity.pid.toString(),
                        ticks.toString(),
                        if (process.clientJar == null) process.repositoryKind else "none",
                    ),
                )
            }
        helper = ProcessBuilder(command).start()
        input = DataInputStream(BufferedInputStream(helper.inputStream))
        output = DataOutputStream(BufferedOutputStream(helper.outputStream))
        Thread({
            try {
                helper.errorStream.reader().use { errors ->
                    val buffer = CharArray(1024)
                    while (true) {
                        val length = errors.read(buffer)
                        if (length < 0) break
                        synchronized(diagnostics) {
                            diagnostics.appendRange(buffer, 0, length)
                            if (diagnostics.length > 4096) diagnostics.delete(0, diagnostics.length - 4096)
                        }
                    }
                }
            } catch (_: IOException) {
            }
        }, "Observer reader diagnostics").apply { isDaemon = true }.start()
    }

    fun prepare(process: JvmProcess) {
        val inspection = mapper.readTree(response(95_000))
        val jar =
            process.clientJar ?: run {
                val repository = Path.of(inspection.required("repository").asText()).toAbsolutePath().normalize()
                val name =
                    process.repositoryEntries.single {
                        if (process.repositoryKind ==
                            "hdos"
                        ) {
                            it == "client-main.jar"
                        } else {
                            it.startsWith("injected-client-")
                        }
                    }
                val candidate = repository.resolve(name).normalize()
                require(
                    candidate.parent == repository && Files.isRegularFile(candidate),
                ) { "Client archive is unavailable." }
                candidate
            }
        plan =
            try {
                process.analyze(jar)
            } catch (error: Exception) {
                throw ObservationException(
                    ObservationFailureKind.CLIENT_LAYOUT,
                    ObservationStage.ANALYZING_CLIENT,
                    error,
                )
            }
        val bytes = mapper.writeValueAsBytes(plan)
        output.writeInt(bytes.size)
        output.write(bytes)
        output.flush()
        networkApi = mapper.readTree(response(95_000)).required("networkApi").asText()
        if (networkApi !in setOf("classic", "wsa", "nio", "pktap")) {
            throw ObservationException(ObservationFailureKind.CLIENT_LAYOUT, ObservationStage.ANALYZING_CLIENT)
        }
        preparing = false
    }

    override fun loginSent(
        connection: Long,
        endpoint: InetSocketAddress?,
        serverPrefixBytes: Int,
    ) {
        if (endpoint != null) {
            require(endpoints.size < 1024 || connection in endpoints) { "Too many observed connections." }
            endpoints[connection] = endpoint
        }
    }

    override fun disconnected(connection: Long) {
        endpoints.remove(connection)
    }

    /** Debugger backends pause at login success; PKTAP uses a validated snapshot of the running JVM. */
    override fun capture(connection: Long): LoginSnapshot {
        output.writeByte(1)
        output.flush()
        val passive = networkApi == "pktap"
        val bytes = response(if (passive) 3000 else 600)
        if (passive &&
            bytes.contentEquals(byteArrayOf(0))
        ) {
            throw IOException("Login contexts are changing; retry capture.")
        }
        DataInputStream(ByteArrayInputStream(bytes)).use { input ->
            require(input.readInt() == 2) { "Missing login cipher context." }
            val paths = ArrayList<String>(2)
            val seeds = ArrayList<IntArray>(2)
            val ciphers =
                List(2) {
                    paths += input.readUTF()
                    val memory = IntArray(256) { input.readInt() }
                    val results = IntArray(256) { input.readInt() }
                    val a = input.readInt()
                    val b = input.readInt()
                    val c = input.readInt()
                    val remaining = input.readInt()
                    if (passive) {
                        val seed = IsaacState(memory, results, a, b, c, remaining).loginSeed()
                        seeds.add(seed)
                        IsaacSnapshot.seeded(seed)
                    } else {
                        require(remaining == 256) { "Login cipher was consumed before capture." }
                        IsaacSnapshot(memory, results, a, b, c, remaining)
                    }
                }
            val world = input.readInt()
            val properties = input.readInt()
            val host = input.readUTF()
            val count = input.readInt()
            require(count in 0..32 && (count > 0 || plan.world == null))
            val masters =
                List(count) {
                    val length = input.readInt()
                    require(length in 13..4096)
                    ByteArray(length).also(input::readFully)
                }
            require(input.read() == -1)
            val endpoint = endpoints[connection]
            val incoming =
                if (passive) {
                    (0..1).singleOrNull {
                        index ->
                        seeds[index].indices.all { seeds[index][it] == seeds[1 - index][it] + 50 }
                    }
                        ?: throw IOException("Login cipher contexts do not belong to the same connection yet.")
                } else {
                    null
                }
            return LoginSnapshot(
                ciphers,
                world,
                host.ifEmpty { endpoint?.address?.hostAddress.orEmpty() },
                properties,
                masters,
                paths,
                incomingCipherIndex = incoming,
                endpointPort = endpoint?.port ?: 43594,
            )
        }
    }

    private fun response(timeout: Long): ByteArray {
        val future =
            executor.submit<ByteArray> {
                val length = input.readInt()
                if (length == -1) {
                    val kind =
                        when (input.readUTF()) {
                            "PERMISSION" -> ObservationFailureKind.PERMISSION
                            "LOGIN_REQUIRED" -> ObservationFailureKind.LOGIN_CONTEXT
                            "INITIALIZING" -> ObservationFailureKind.PREPARATION
                            "LAYOUT" ->
                                if (preparing) {
                                    ObservationFailureKind.CLIENT_LAYOUT
                                } else {
                                    ObservationFailureKind.LOGIN_CONTEXT
                                }
                            else ->
                                if (preparing) ObservationFailureKind.RUNTIME else ObservationFailureKind.LOGIN_CONTEXT
                        }
                    throw ObservationException(
                        kind,
                        if (preparing) ObservationStage.STARTING_READER else ObservationStage.RECOVERING_LOGIN,
                    )
                }
                require(length in 1..1024 * 1024) { "Invalid memory reader response." }
                ByteArray(length).also(input::readFully)
            }
        try {
            return future.get(timeout, TimeUnit.MILLISECONDS)
        } catch (error: Exception) {
            helper.destroyForcibly()
            future.cancel(true)
            val detail = synchronized(diagnostics) { diagnostics.toString().trim() }
            val cause = (error as? ExecutionException)?.cause ?: error
            if (cause is ObservationException) throw cause
            val failure =
                ObservationException(
                    if (preparing) ObservationFailureKind.RUNTIME else ObservationFailureKind.LOGIN_CONTEXT,
                    if (preparing) ObservationStage.STARTING_READER else ObservationStage.RECOVERING_LOGIN,
                    error,
                )
            if (detail.isNotEmpty()) failure.addSuppressed(IOException(detail))
            throw failure
        }
    }

    override fun close() {
        // This is RSProx's helper process, never the observed client.
        if (helper.isAlive) helper.destroyForcibly()
        executor.shutdownNow()
        try {
            output.close()
        } catch (_: IOException) {
        }
        try {
            input.close()
        } catch (_: IOException) {
        }
        try {
            if (!helper.waitFor(2, TimeUnit.SECONDS)) throw IOException("Memory reader did not exit after termination.")
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
    }
}
