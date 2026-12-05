package net.rsprox.observer.macos

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.LongByReference
import org.w3c.dom.Element
import org.xml.sax.helpers.DefaultHandler
import java.io.ByteArrayInputStream
import java.io.IOException
import java.nio.file.FileVisitOption
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.PosixFilePermissions
import java.security.MessageDigest
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

/** Installs an on-demand root-owned broker; matching client JDKs are never installed or executed as root. */
public object MacCaptureService {
    private const val LABEL = "net.rsprox.observer"
    private const val HOME = "/Library/Application Support/RSProx/Observer"
    private const val PLIST = "/Library/LaunchDaemons/$LABEL.plist"
    private const val DEBUG_POLICY_BIT = 4
    private const val SOCKET_MODE = 0b110_110_110 // launchd requires decimal file modes (0666).
    private const val STOP_ATTEMPTS = 150
    private const val MAX_DESCRIPTOR_BYTES = 64 * 1024
    private const val REGISTRATION_TIMEOUT_SECONDS = 1L

    public enum class ComponentStatus {
        MISSING,
        UPDATE_REQUIRED,
        UNAVAILABLE,
        READY,
        UNKNOWN,
    }

    public data class SetupStatus(
        public val debuggingAllowed: Boolean?,
        public val component: ComponentStatus,
        public val appleSilicon: Boolean?,
        public val componentPresent: Boolean,
    ) {
        public val complete: Boolean get() = debuggingAllowed == true && component == ComponentStatus.READY
    }

    private val packagedHash: String? by lazy {
        runCatching {
            javaClass.getResourceAsStream("/net/rsprox/observer/macos-observer.jar")?.use { input ->
                val hash = MessageDigest.getInstance("SHA-256")
                val buffer = ByteArray(65536)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    hash.update(buffer, 0, count)
                }
                hash.digest().joinToString("") { "%02x".format(it) }
            }
        }.getOrNull()
    }

    @Suppress("ktlint:standard:function-naming")
    private interface Policy : Library {
        fun csr_get_active_config(value: IntByReference): Int

        fun sysctlbyname(
            name: String,
            old: Pointer,
            size: LongByReference,
            value: Pointer?,
            valueSize: Long,
        ): Int
    }

    public fun debuggingAllowed(): Boolean? =
        runCatching {
            val value = IntByReference()
            val result = Native.load("System", Policy::class.java).csr_get_active_config(value)
            if (result == 0) value.value and DEBUG_POLICY_BIT != 0 else null
        }.getOrNull()

    public fun installed(): Boolean = Files.isRegularFile(Path.of(PLIST)) && Files.exists(MacProtocol.socket)

    public fun present(): Boolean = Files.exists(Path.of(HOME)) || Files.exists(Path.of(PLIST))

    /** Passive preflight: no authorization, target inspection, socket connection or helper startup. */
    public fun setupStatus(): SetupStatus {
        require(System.getProperty("os.name").startsWith("Mac"))
        return SetupStatus(debuggingAllowed(), componentStatus(), appleSilicon(), present())
    }

    private fun appleSilicon(): Boolean? =
        runCatching {
            Memory(Int.SIZE_BYTES.toLong()).use { value ->
                val result =
                    Native.load("System", Policy::class.java).sysctlbyname(
                        "hw.optional.arm64",
                        value,
                        LongByReference(value.size()),
                        null,
                        0,
                    )
                if (result == 0) {
                    value.getInt(0) != 0
                } else if (System.getProperty("os.arch") in setOf("aarch64", "arm64")) {
                    true
                } else {
                    null
                }
            }
        }.getOrNull()

    private fun componentStatus(): ComponentStatus =
        runCatching {
            val descriptor = Path.of(PLIST)
            if (!Files.exists(descriptor)) return ComponentStatus.MISSING
            if (Files.isSymbolicLink(descriptor) || Files.getOwner(descriptor).name != "root") {
                return ComponentStatus.UNKNOWN
            }
            val hash = packagedHash ?: return ComponentStatus.UNKNOWN
            val bytes = Files.newInputStream(descriptor).use { it.readNBytes(MAX_DESCRIPTOR_BYTES + 1) }
            if (!currentDescriptor(bytes, hash)) return ComponentStatus.UPDATE_REQUIRED
            if (!Files.exists(MacProtocol.socket)) return ComponentStatus.UNAVAILABLE
            val process =
                ProcessBuilder("/bin/launchctl", "print", "system/$LABEL")
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start()
            try {
                if (!process.waitFor(REGISTRATION_TIMEOUT_SECONDS, TimeUnit.SECONDS)) return ComponentStatus.UNKNOWN
                if (process.exitValue() == 0) ComponentStatus.READY else ComponentStatus.UNAVAILABLE
            } finally {
                if (process.isAlive) process.destroyForcibly()
            }
        }.getOrDefault(ComponentStatus.UNKNOWN)

    private fun currentDescriptor(
        bytes: ByteArray,
        hash: String,
    ): Boolean {
        require(bytes.size <= MAX_DESCRIPTOR_BYTES)
        val factory =
            DocumentBuilderFactory.newInstance().apply {
                setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
                setFeature("http://xml.org/sax/features/external-general-entities", false)
                setFeature("http://xml.org/sax/features/external-parameter-entities", false)
                setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
                setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "")
                setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "")
                isXIncludeAware = false
                isExpandEntityReferences = false
            }
        val builder = factory.newDocumentBuilder().apply { setErrorHandler(DefaultHandler()) }
        val root = builder.parse(ByteArrayInputStream(bytes)).documentElement
        require(root.tagName == "plist")
        val descriptor = dictionary(elements(root).single())
        if (descriptor["Label"]?.textContent != LABEL) return false
        val arguments = elements(checkNotNull(descriptor["ProgramArguments"])).map { it.textContent }
        val jarIndex = arguments.indexOf("-jar") + 1
        if (jarIndex == 0 || jarIndex >= arguments.size) return false
        val jar = Path.of(arguments[jarIndex]).normalize()
        val directory = jar.parent ?: return false
        if (jar.fileName.toString() != "observer.jar" || directory.parent != Path.of(HOME)) return false
        if (!directory.fileName.toString().matches(Regex("$hash-[0-9a-f]{64}"))) return false
        if (Path.of(arguments.first()).normalize() != directory.resolve("runtime/bin/java")) return false
        val sockets = descriptor["Sockets"]?.let(::dictionary) ?: return false
        val capture = sockets[MacProtocol.ACTIVATION_SOCKET]?.let(::dictionary) ?: return false
        return capture["SockPathName"]?.textContent == MacProtocol.socket.toString() &&
            descriptor["RunAtLoad"]?.tagName != "true" &&
            descriptor["KeepAlive"] == null
    }

    private fun elements(parent: Element): List<Element> =
        (0 until parent.childNodes.length).mapNotNull { parent.childNodes.item(it) as? Element }

    private fun dictionary(parent: Element): Map<String, Element> {
        require(parent.tagName == "dict")
        val entries = elements(parent)
        require(entries.size % 2 == 0)
        val result =
            entries.chunked(2).associate { (key, value) ->
                require(key.tagName == "key")
                key.textContent to value
            }
        require(result.size * 2 == entries.size)
        return result
    }

    /** The normal macOS administrator prompt is shown only for service installation/replacement. */
    public fun install(): Boolean {
        require(System.getProperty("os.name").startsWith("Mac"))
        val runtime = Path.of(System.getProperty("java.home")).toRealPath()
        require(Files.isRegularFile(runtime.resolve("bin/java"))) { "RSProx's bundled Java runtime is unavailable." }
        val bytes =
            javaClass.getResourceAsStream("/net/rsprox/observer/macos-observer.jar")?.use { it.readAllBytes() }
                ?: throw IOException("The packaged macOS capture service is missing. Rebuild RSProx or reload Gradle.")
        val hash = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        val staging =
            Files.createTempDirectory(
                "rsprox-capture-",
                PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rwx------")),
            )
        try {
            val jar = staging.resolve("observer.jar")
            Files.write(jar, bytes)
            val archive = staging.resolve("runtime.zip")
            archiveRuntime(runtime, archive)
            val archiveHash = digest(archive)
            val version = "$hash-$archiveHash"
            val destination = "$HOME/$version"
            val preparing = "$HOME/.install-$version"
            val descriptor = staging.resolve("service.plist")
            Files.writeString(descriptor, plist(destination))
            val descriptorHash = digest(descriptor)
            val command =
                buildString {
                    appendLine("#!/bin/sh")
                    appendLine("set -eu")
                    appendLine("test \"${'$'}(/usr/bin/id -u)\" = 0")
                    appendLine("test ! -L '/Library/Application Support/RSProx'")
                    appendLine("test ! -L ${quote(HOME)}")
                    appendLine(
                        "/usr/bin/install -d -o root -g wheel -m 755 '/Library/Application Support/RSProx' ${quote(
                            HOME,
                        )}",
                    )
                    appendLine("test ! -L ${quote(destination)}")
                    appendLine("if test ! -d ${quote(destination)}; then")
                    appendLine("  test ! -L ${quote(preparing)}")
                    appendLine("  /usr/bin/install -d -o root -g wheel -m 700 ${quote(preparing)}")
                    appendLine(
                        "  /usr/bin/install -o root -g wheel -m 600 ${quote(
                            archive.toString(),
                        )} ${quote("$preparing/runtime.zip")}",
                    )
                    appendLine(verify("$preparing/runtime.zip", archiveHash))
                    appendLine("  /usr/bin/ditto -xk ${quote("$preparing/runtime.zip")} ${quote("$preparing/runtime")}")
                    appendLine("  /bin/chmod 755 ${quote("$preparing/runtime/bin/java")}")
                    appendLine(
                        "  /usr/bin/install -o root -g wheel -m 600 ${quote(
                            jar.toString(),
                        )} ${quote("$preparing/observer.jar")}",
                    )
                    appendLine("  /usr/sbin/chown -R root:wheel ${quote(preparing)}")
                    appendLine("  /bin/chmod -R go-w ${quote(preparing)}")
                    appendLine(verify("$preparing/observer.jar", hash))
                    appendLine("  /bin/rm ${quote("$preparing/runtime.zip")}")
                    appendLine("  /bin/mv ${quote(preparing)} ${quote(destination)}")
                    appendLine("fi")
                    appendLine(
                        "test \"${'$'}(/usr/bin/shasum -a 256 ${quote(
                            "$destination/observer.jar",
                        )} | /usr/bin/cut -d ' ' -f 1)\" = '$hash'",
                    )
                    appendLine("/usr/bin/install -d -o root -g wheel -m 700 ${quote("$HOME/tmp")}")
                    appendLine(
                        "/usr/bin/install -o root -g wheel -m 600 ${quote(
                            descriptor.toString(),
                        )} ${quote("$HOME/service.plist.new")}",
                    )
                    appendLine(verify("$HOME/service.plist.new", descriptorHash))
                    appendLine(
                        "${quote("$destination/runtime/bin/java")} -Djava.io.tmpdir=${quote("$HOME/tmp")} " +
                            "-Djna.tmpdir=${quote(
                                "$HOME/tmp",
                            )} -Djna.nosys=true -jar ${quote("$destination/observer.jar")} --check",
                    )
                    appendLine("/bin/rm -f ${quote("$HOME/service.plist.previous")}")
                    appendLine(
                        "if test -f ${quote(
                            PLIST,
                        )}; then /usr/bin/install -m 600 ${quote(PLIST)} ${quote("$HOME/service.plist.previous")}; fi",
                    )
                    appendLine(stopService())
                    appendLine(
                        "if test -S ${quote(
                            MacProtocol.socket.toString(),
                        )}; then /bin/rm -f ${quote(MacProtocol.socket.toString())}; fi",
                    )
                    appendLine(
                        "/usr/bin/install -o root -g wheel -m 644 ${quote("$HOME/service.plist.new")} ${quote(PLIST)}",
                    )
                    appendLine("/bin/launchctl enable system/$LABEL")
                    appendLine("if ! /bin/launchctl bootstrap system ${quote(PLIST)}; then")
                    appendLine("  if test -f ${quote("$HOME/service.plist.previous")}; then")
                    appendLine(
                        "    /usr/bin/install -o root -g wheel -m 644 ${quote(
                            "$HOME/service.plist.previous",
                        )} ${quote(PLIST)}",
                    )
                    appendLine("    /bin/launchctl bootstrap system ${quote(PLIST)} || true")
                    appendLine("  else /bin/rm -f ${quote(PLIST)}; fi")
                    appendLine("  exit 1")
                    appendLine("fi")
                }
            if (!authorize(
                    command,
                    "RSProx needs permission to install its on-demand capture component.",
                )
            ) {
                return false
            }
            repeat(150) {
                if (installed()) return true
                Thread.sleep(100)
            }
            throw IOException("The macOS capture component was registered but its listener is unavailable.")
        } finally {
            Files.newDirectoryStream(staging).use { files -> files.forEach(Files::deleteIfExists) }
            Files.deleteIfExists(staging)
        }
    }

    public fun uninstall(): Boolean {
        require(System.getProperty("os.name").startsWith("Mac"))
        val command =
            buildString {
                appendLine("set -eu")
                appendLine("test \"${'$'}(/usr/bin/id -u)\" = 0")
                appendLine("test ! -L '/Library/Application Support/RSProx'")
                appendLine("test ! -L ${quote(HOME)}")
                appendLine(
                    "if test -d ${quote(HOME)}; then test \"${'$'}(/usr/bin/stat -f %u ${quote(HOME)})\" = 0; fi",
                )
                appendLine(stopService())
                appendLine("/bin/rm -f ${quote(PLIST)}")
                appendLine(
                    "if test -S ${quote(
                        MacProtocol.socket.toString(),
                    )}; then /bin/rm -f ${quote(MacProtocol.socket.toString())}; fi",
                )
                appendLine("/bin/rm -rf ${quote(HOME)}")
            }
        return authorize(command, "RSProx needs permission to remove its on-demand capture component.")
    }

    private fun authorize(
        command: String,
        prompt: String,
    ): Boolean {
        // These commands are immutable once handed to the Apple-signed authorization agent.
        val escaped = command.replace("\\", "\\\\").replace("\"", "\\\"")
        val appleScript = "do shell script \"$escaped\" with prompt \"$prompt\" with administrator privileges"
        val process = ProcessBuilder("/usr/bin/osascript", "-e", appleScript).redirectErrorStream(true).start()
        val response = FutureTask { process.inputStream.readNBytes(8193) }
        Thread(response, "macOS capture setup output").apply { isDaemon = true }.start()
        try {
            if (!process.waitFor(120, TimeUnit.SECONDS)) throw IOException("macOS capture setup timed out.")
            val text = String(response.get(2, TimeUnit.SECONDS), Charsets.UTF_8)
            if (process.exitValue() != 0) {
                if (text.contains("-128")) return false
                throw IOException(text.take(8192).ifBlank { "macOS capture setup failed." })
            }
            return true
        } finally {
            if (process.isAlive) process.destroy()
            process.inputStream.close()
            response.cancel(true)
        }
    }

    /** Flatten runtime links into ordinary ZIP entries; extraction cannot create links outside the service. */
    private fun archiveRuntime(
        runtime: Path,
        archive: Path,
    ) {
        var total = 0L
        ZipOutputStream(Files.newOutputStream(archive)).use { zip ->
            Files.walk(runtime, FileVisitOption.FOLLOW_LINKS).use { paths ->
                paths.filter { Files.isRegularFile(it) }.sorted().forEach { path ->
                    val name = runtime.relativize(path).toString().replace('\\', '/')
                    require(name.isNotEmpty() && name.split('/').none { it == ".." } && '\n' !in name && '\r' !in name)
                    zip.putNextEntry(ZipEntry(name).apply { time = 0 })
                    Files.newInputStream(path).use { input ->
                        val buffer = ByteArray(65536)
                        while (true) {
                            if (Thread.currentThread().isInterrupted) throw InterruptedException()
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            require(total <= 2L * 1024 * 1024 * 1024) { "RSProx's Java runtime is too large." }
                            zip.write(buffer, 0, count)
                        }
                    }
                    zip.closeEntry()
                }
            }
        }
    }

    private fun digest(path: Path): String {
        val hash = MessageDigest.getInstance("SHA-256")
        Files.newInputStream(path).use { input ->
            val buffer = ByteArray(65536)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                hash.update(buffer, 0, count)
            }
        }
        return hash.digest().joinToString("") { "%02x".format(it) }
    }

    private fun verify(
        path: String,
        expected: String,
    ): String = "test \"${'$'}(/usr/bin/shasum -a 256 ${quote(path)} | /usr/bin/cut -d ' ' -f 1)\" = '$expected'"

    /** Older brokers unlink their socket on exit; wait before replacing the listener or installed files. */
    private fun stopService(): String =
        """
        previous_pid=${'$'}(/bin/launchctl print system/$LABEL 2>/dev/null | /usr/bin/awk '${'$'}1 == "pid" { print ${'$'}3; exit }')
        /bin/launchctl bootout system/$LABEL 2>/dev/null || true
        if test -n "${'$'}previous_pid"; then
          attempts=0
          while /bin/kill -0 "${'$'}previous_pid" 2>/dev/null; do
            if test "${'$'}attempts" -ge $STOP_ATTEMPTS; then
              echo 'The previous capture component did not stop.' >&2
              exit 1
            fi
            attempts=${'$'}((attempts + 1))
            /bin/sleep 0.1
          done
        fi
        """.trimIndent()

    private fun plist(directory: String): String =
        """
        <?xml version="1.0" encoding="UTF-8"?>
        <!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
        <plist version="1.0"><dict>
          <key>Label</key><string>$LABEL</string>
          <key>ProgramArguments</key><array>
            <string>$directory/runtime/bin/java</string>
            <string>-Xms16m</string><string>-Xmx256m</string>
            <string>-Djava.io.tmpdir=$HOME/tmp</string><string>-Djna.tmpdir=$HOME/tmp</string>
            <string>-Djna.nosys=true</string><string>-Duser.home=$HOME</string>
            <string>-jar</string><string>$directory/observer.jar</string>
          </array>
          <key>Sockets</key><dict><key>${MacProtocol.ACTIVATION_SOCKET}</key><dict>
            <key>SockPathName</key><string>${MacProtocol.socket}</string>
            <key>SockPathMode</key><integer>$SOCKET_MODE</integer>
            <key>SockType</key><string>stream</string>
          </dict></dict>
          <key>ThrottleInterval</key><integer>1</integer>
          <key>ProcessType</key><string>Background</string>
          <key>StandardErrorPath</key><string>$HOME/service.log</string>
        </dict></plist>
        """.trimIndent()

    private fun quote(value: String): String = "'${value.replace("'", "'\\''")}'"
}
