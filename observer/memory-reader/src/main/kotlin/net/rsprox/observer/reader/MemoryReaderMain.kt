@file:Suppress("JAVA_MODULE_DOES_NOT_EXPORT_PACKAGE")

package net.rsprox.observer.reader

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.sun.jna.platform.win32.Win32Exception
import net.rsprox.observer.linux.LinuxPermissionException
import net.rsprox.observer.macos.MacPermissionException
import sun.jvm.hotspot.HotSpotAgent
import sun.jvm.hotspot.oops.BooleanField
import sun.jvm.hotspot.oops.Field
import sun.jvm.hotspot.oops.InstanceKlass
import sun.jvm.hotspot.oops.IntField
import sun.jvm.hotspot.oops.Oop
import sun.jvm.hotspot.oops.OopField
import sun.jvm.hotspot.oops.OopUtilities
import sun.jvm.hotspot.oops.TypeArray
import sun.jvm.hotspot.runtime.VM
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.util.ArrayDeque
import java.util.concurrent.TimeUnit

/** Private, framed pipe protocol. No snapshots or network payloads are written to disk. */
public class MemoryReaderMain private constructor(
    private val memory: ProcessMemory,
    private val output: DataOutputStream,
    private val repositoryKind: String,
) {
    private class AlreadyConnected : IOException("Observation requires the login screen.")

    private class InitializingContext(
        message: String,
    ) : IOException(message)

    private class StartupPending(
        cause: InitializingContext,
    ) : IOException("The client is still starting.", cause)

    private val mapper = ObjectMapper()
    private val input = DataInputStream(BufferedInputStream(System.`in`))
    private lateinit var client: InstanceKlass
    private lateinit var plan: JsonNode
    private val bindings = HashMap<String, Binding>()
    private var masterPaths: List<FieldPath> = emptyList()

    private data class Binding(
        val owner: InstanceKlass,
        val field: Field,
    )

    private class FieldPath(
        val owner: InstanceKlass,
        val fields: List<OopField>,
    ) {
        fun read(): Oop? {
            var value: Oop? = owner.javaMirror
            for (field in fields) value = field.getValue(value ?: return null)
            return value
        }

        fun child(field: OopField): FieldPath = FieldPath(owner, fields + field)
    }

    private data class Node(
        val value: Oop,
        val path: FieldPath,
    )

    private fun run() {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(90)
        val repository = repository(deadline)
        frame(mapper.writeValueAsBytes(mapOf("repository" to repository)))
        plan = mapper.readTree(readFrame())
        lateinit var socketApi: String
        while (true) {
            try {
                memory.invalidate()
                if (plan.path("roots").isEmpty) {
                    val type = VM.getVM().classLoaderDataGraph.find("client")
                    if (type !is InstanceKlass || !type.isInitialized) {
                        throw InitializingContext("Client is initializing.")
                    }
                    client = type
                    val state = integer(plan.get("state"))
                    if (state >= 20) throw AlreadyConnected()
                    if (state != 10 && state != 11) {
                        throw InitializingContext("Client has not reached the login screen.")
                    }
                    prepareMasterPaths()
                } else {
                    for (anchor in plan.required("roots")) {
                        val root = binding(anchor)
                        if (!root.owner.isInitialized) throw InitializingContext("Client is initializing.")
                    }
                }
                capture(requireCiphers = false)
                socketApi = networkApi()
                break
            } catch (error: IOException) {
                if (error is AlreadyConnected) throw error
                if (System.nanoTime() >= deadline) {
                    if (error is InitializingContext) throw StartupPending(error)
                    throw error
                }
                Thread.sleep(100)
            } catch (error: RuntimeException) {
                if (System.nanoTime() >= deadline) throw error
                Thread.sleep(100)
            }
        }
        frame(mapper.writeValueAsBytes(mapOf("networkApi" to socketApi)))
        while (true) {
            when (input.read()) {
                -1, 0 -> return
                1 -> {
                    memory.invalidate()
                    if (System.getProperty("os.name").startsWith("Mac")) {
                        try {
                            frame(capture(requireCiphers = true))
                        } catch (_: IOException) {
                            frame(byteArrayOf(0))
                        } catch (_: RuntimeException) {
                            frame(byteArrayOf(0))
                        }
                    } else {
                        frame(capture(requireCiphers = true))
                    }
                }
                else -> throw IOException("Invalid memory reader command.")
            }
        }
    }

    private fun repository(deadline: Long): String {
        while (true) {
            try {
                memory.invalidate()
                val hdos = repositoryKind == "hdos"
                val launcher =
                    VM.getVM().classLoaderDataGraph.find(
                        if (hdos) "hdos/Launcher" else "net/runelite/launcher/Launcher",
                    ) as? InstanceKlass
                val field =
                    if (hdos) {
                        launcher?.staticFields?.filterIsInstance<OopField>()?.singleOrNull {
                            it.signature.asString() == "Ljava/io/File;"
                        }
                    } else {
                        launcher?.findField("REPO_DIR", "Ljava/io/File;")
                    }
                var repository = ""
                if (field is OopField && field.isStatic) {
                    val file =
                        field.getValue(checkNotNull(launcher).javaMirror)
                            ?: throw InitializingContext("Launcher repository is initializing.")
                    val path = (file.klass as InstanceKlass).findField("path", "Ljava/lang/String;") as OopField
                    repository = OopUtilities.stringOopToString(path.getValue(file))
                    if (hdos) repository += "/code"
                }
                if (repositoryKind != "none" &&
                    repository.isEmpty()
                ) {
                    throw InitializingContext("Launcher repository is initializing.")
                }
                return repository
            } catch (error: IOException) {
                retryMetadata(deadline, error)
            } catch (error: RuntimeException) {
                retryMetadata(deadline, error)
            }
        }
    }

    private fun retryMetadata(
        deadline: Long,
        error: Exception,
    ) {
        if (System.nanoTime() >= deadline) {
            if (error is InitializingContext) throw StartupPending(error)
            throw IOException("Client metadata initialization timed out.", error)
        }
        Thread.sleep(100)
    }

    private fun networkApi(): String {
        if (System.getProperty("os.name").startsWith("Mac")) return "pktap"
        if (VM.getVM().getSystemProperty("java.specification.version") == "11") return "classic"
        val socket =
            VM.getVM().classLoaderDataGraph.find("java/net/SocketImpl") as? InstanceKlass
                ?: throw InitializingContext("Socket implementation is initializing.")
        val field = socket.findField("USE_PLAINSOCKETIMPL", "Z")
        if (!socket.isInitialized) throw InitializingContext("Socket implementation is initializing.")
        if (field !is BooleanField) throw IOException("Unsupported socket implementation.")
        return if (field.getValue(socket.javaMirror)) {
            "classic"
        } else if (System.getProperty("os.name") == "Linux") {
            "nio"
        } else {
            "wsa"
        }
    }

    private fun binding(anchor: JsonNode): Binding {
        val key =
            anchor.required("owner").asText() + "." + anchor.required("name").asText() +
                anchor.required("descriptor").asText()
        return bindings.getOrPut(key) {
            val owner =
                VM.getVM().classLoaderDataGraph.find(anchor.get("owner").asText()) as? InstanceKlass
                    ?: throw InitializingContext("Client context class is initializing.")
            val field = owner.findField(anchor.get("name").asText(), anchor.get("descriptor").asText())
            if (field == null || !field.isStatic) throw IOException("Client context field is unavailable.")
            Binding(owner, field)
        }
    }

    private fun integer(anchor: JsonNode): Int {
        val binding = binding(anchor)
        return (binding.field as IntField).getValue(binding.owner.javaMirror) * anchor.get("multiplier").asInt()
    }

    private fun capture(requireCiphers: Boolean): ByteArray {
        val cipherName = plan.required("cipher").required("className").asText()
        val queue = roots()
        val seen = HashSet<Long>()
        val ciphers = ArrayList<Node>()
        while (queue.isNotEmpty() && seen.size < 750 && ciphers.size < 2) {
            val node = queue.remove()
            if (!seen.add(node.value.handle.asLongValue())) continue
            if (node.value.klass.name
                    .asString() == cipherName
            ) {
                ciphers.add(node)
            } else {
                children(queue, node)
            }
        }
        if (requireCiphers && ciphers.size != 2) throw IOException("Expected two reachable ISAAC contexts.")
        val bytes = ByteArrayOutputStream(8192)
        DataOutputStream(bytes).use { out ->
            out.writeInt(ciphers.size)
            for (node in ciphers) {
                val location =
                    buildString {
                        append(
                            node.path.owner.name
                                .asString(),
                        )
                        for (field in node.path.fields) append('.').append(field.id.name)
                    }
                out.writeUTF(location)
                writeCipher(out, node.value)
            }
            writeContext(out)
        }
        return bytes.toByteArray()
    }

    private fun writeCipher(
        out: DataOutputStream,
        cipher: Oop,
    ) {
        val type = cipher.klass as InstanceKlass
        val layout = plan.get("cipher")
        for (role in listOf("memory", "results")) {
            val field = type.findField(layout.get(role).asText(), "[I") as OopField
            val value = field.getValue(cipher)
            if (value !is TypeArray || value.length != 256L) throw IOException("Invalid ISAAC array.")
            repeat(256) { out.writeInt(value.getIntAt(it.toLong())) }
        }
        for (role in listOf("accumulator", "lastResult", "counter", "remaining")) {
            val scalar = layout.get(role)
            val field = type.findField(scalar.get("name").asText(), "I") as IntField
            out.writeInt(field.getValue(cipher) * scalar.get("multiplier").asInt())
        }
    }

    private fun writeContext(out: DataOutputStream) {
        if (plan.path("world").isNull) {
            // HDOS metadata is resolved from the observed endpoint outside the debugger thread.
            out.writeInt(0)
            out.writeInt(0)
            out.writeUTF("")
            out.writeInt(0)
            return
        }
        val world = integer(plan.get("world"))
        if (world !in 1..65535) throw IOException("Invalid client world.")
        out.writeInt(world)
        out.writeInt(integer(plan.get("properties")))
        val hostAnchor = plan.get("host")
        val host =
            if (hostAnchor.isNull) {
                ""
            } else {
                val binding = binding(hostAnchor)
                val value = (binding.field as OopField).getValue(binding.owner.javaMirror)
                if (value == null) "" else OopUtilities.stringOopToString(value)
            }
        if (host.length > 253) throw IOException("Invalid client world hostname.")
        out.writeUTF(host)
        val masters = ArrayList<ByteArray>()
        for (path in masterPaths) {
            val master = masterIndex(path.read()) ?: continue
            if (masters.none { it.contentEquals(master) }) masters.add(master)
        }
        if (masters.isEmpty() || masters.size > 32) throw IOException("Client cache context is unavailable.")
        out.writeInt(masters.size)
        for (master in masters) {
            out.writeInt(master.size)
            out.write(master)
        }
    }

    private fun roots(): ArrayDeque<Node> {
        val queue = ArrayDeque<Node>()
        if (!plan.path("roots").isEmpty) {
            for (anchor in plan.required("roots")) {
                val root = binding(anchor)
                val field = root.field as OopField
                val value = field.getValue(root.owner.javaMirror) ?: continue
                queue.add(Node(value, FieldPath(root.owner, listOf(field))))
            }
            return queue
        }
        for (field in client.staticFields.filterIsInstance<OopField>()) {
            val value = field.getValue(client.javaMirror) ?: continue
            queue.add(Node(value, FieldPath(client, listOf(field))))
        }
        return queue
    }

    private fun children(
        queue: ArrayDeque<Node>,
        node: Node,
    ) {
        val type = node.value.klass as? InstanceKlass ?: return
        val name = type.name.asString()
        if (('/' in name && !name.startsWith("hdos/")) || name.startsWith('[')) return
        for (field in type.allFields.filterIsInstance<OopField>()) {
            if (field.isStatic) continue
            val value = field.getValue(node.value) ?: continue
            queue.add(Node(value, node.path.child(field)))
        }
    }

    private fun prepareMasterPaths() {
        val queue = roots()
        val seen = HashSet<Long>()
        val paths = ArrayList<FieldPath>()
        while (queue.isNotEmpty() && seen.size < 750) {
            val node = queue.remove()
            if (!seen.add(node.value.handle.asLongValue())) continue
            if (masterIndex(node.value) != null) paths.add(node.path) else children(queue, node)
        }
        if (paths.isEmpty() || paths.size > 32) throw IOException("Client cache context is initializing.")
        masterPaths = paths
    }

    private fun masterIndex(value: Oop?): ByteArray? {
        if (value !is TypeArray || value.klass.name.asString() != "[B") return null
        val size = value.length
        if (size !in 13L..4096L || (size - 5) % 8 != 0L || value.getByteAt(0) != 0.toByte()) return null
        val length = size.toInt()
        var declared = 0
        for (index in 1..4) declared = (declared shl 8) or (value.getByteAt(index.toLong()).toInt() and 255)
        if (declared != length - 5) return null
        return ByteArray(length) { value.getByteAt(it.toLong()) }
    }

    private fun readFrame(): ByteArray {
        val length = input.readInt()
        if (length !in 1..MAX_FRAME) throw IOException("Invalid reader frame length.")
        return ByteArray(length).also(input::readFully)
    }

    private fun frame(bytes: ByteArray) {
        if (bytes.size > MAX_FRAME) throw IOException("Reader response is too large.")
        output.writeInt(bytes.size)
        output.write(bytes)
        output.flush()
    }

    public companion object {
        private const val MAX_FRAME: Int = 1024 * 1024

        @JvmStatic
        public fun main(args: Array<String>) {
            val output = DataOutputStream(BufferedOutputStream(System.out))
            // SA diagnostics must never corrupt the binary response channel.
            System.setOut(System.err)
            require(args.size == 3 && args[2] in setOf("none", "runelite", "hdos")) {
                "Reader requires a process identity and repository kind."
            }
            var attached = false
            try {
                val memory = ProcessMemory.open(Integer.parseUnsignedInt(args[0]), args[1].toLong())
                val agent = HotSpotAgent()
                try {
                    agent.attach(memory)
                    attached = true
                    MemoryReaderMain(memory, output, args[2]).run()
                } finally {
                    try {
                        agent.detach()
                    } finally {
                        memory.detach()
                    }
                }
            } catch (error: Exception) {
                // Structured failure codes cross the pipe; exception text remains only in local stderr.
                val code =
                    when {
                        error is MacPermissionException ||
                            error is LinuxPermissionException ||
                            (error is Win32Exception && error.errorCode in setOf(5, 1314)) -> "PERMISSION"
                        error is AlreadyConnected -> "LOGIN_REQUIRED"
                        error is StartupPending -> "INITIALIZING"
                        attached -> "LAYOUT"
                        else -> "READER_FAILED"
                    }
                runCatching {
                    output.writeInt(-1)
                    output.writeUTF(code)
                    output.flush()
                }
                throw error
            }
        }
    }
}
