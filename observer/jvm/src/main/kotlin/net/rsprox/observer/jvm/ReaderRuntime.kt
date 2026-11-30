package net.rsprox.observer.jvm

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.URI
import java.net.URLEncoder
import java.nio.channels.FileChannel
import java.nio.channels.FileLock
import java.nio.channels.OverlappingFileLockException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.security.MessageDigest
import java.util.Properties
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.zip.ZipFile
import kotlin.streams.toList

/** Runs the reader with the target JVM and provisions only its missing SA module. */
internal class ReaderRuntime(
    directory: Path,
) {
    private val directory = directory.toAbsolutePath().normalize()
    private val http =
        OkHttpClient
            .Builder()
            .connectTimeout(
                15,
                TimeUnit.SECONDS,
            ).readTimeout(30, TimeUnit.SECONDS)
            .followSslRedirects(false)
            .build()

    data class Environment(
        val home: Path,
        val agentJar: Path? = null,
        val agentOnClasspath: Boolean = false,
    ) {
        val javaExecutable: Path
            get() =
                home.resolve(
                    if (System.getProperty("os.name").startsWith("Windows")) "bin/java.exe" else "bin/java",
                )
    }

    private val mac = System.getProperty("os.name").startsWith("Mac")
    private val architectures =
        if (mac) setOf("x86_64", "amd64", "aarch64", "arm64") else setOf("x86_64", "amd64")
    private val javaExecutable = if (System.getProperty("os.name").startsWith("Windows")) "bin/java.exe" else "bin/java"
    private val jvmLibrary =
        if (mac) {
            "lib/server/libjvm.dylib"
        } else if (System.getProperty("os.name") == "Linux") {
            "lib/server/libjvm.so"
        } else {
            "bin/server/jvm.dll"
        }

    @Synchronized
    fun resolve(target: Path): Environment {
        val home =
            target
                .toAbsolutePath()
                .normalize()
                .parent.parent.parent
        if (!Files.isRegularFile(home.resolve(javaExecutable))) {
            throw IOException("The client's Java executable is unavailable.")
        }
        val release = Properties().apply { Files.newInputStream(home.resolve("release")).use(::load) }
        if (release.getProperty("JAVA_RUNTIME_VERSION").isNullOrBlank()) inspectRuntime(home, release)

        fun property(name: String): String = release.getProperty(name, "").removeSurrounding("\"")
        val version = property("JAVA_RUNTIME_VERSION")
        val major = version.substringBefore('.')
        require(
            version.matches(Regex("(?:11|17|21)\\.\\d+\\.\\d+(?:\\.\\d+)?\\+\\d+(?:-LTS)?")) && (major != "21" || mac),
        ) {
            "Unsupported client Java version: $version."
        }
        if (Files.isRegularFile(home.resolve("jmods/jdk.hotspot.agent.jmod"))) {
            return Environment(home)
        }
        val targetHash = sha256(target)
        val destination = directory.resolve("agent-${hex(targetHash)}")
        Files.createDirectories(directory)
        FileChannel.open(directory.resolve(".lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE).use {
            channel ->
            lock(channel).use {
                if (cached(destination, version)) {
                    return Environment(
                        home,
                        destination.resolve("jdk.hotspot.agent.jar"),
                        mac || property("IMPLEMENTOR") == "AdoptOpenJDK",
                    )
                }
                val homes = linkedSetOf(Path.of(System.getProperty("java.home")))
                System.getenv("JAVA_HOME")?.takeIf { it.isNotBlank() }?.let { homes.add(Path.of(it)) }
                children(Path.of(System.getProperty("user.home"), ".jdks")).forEach { homes.add(it) }
                if (System.getProperty("os.name") == "Linux") {
                    children(Path.of("/usr/lib/jvm")).forEach { homes.add(it) }
                }
                if (mac) {
                    children(
                        Path.of("/Library/Java/JavaVirtualMachines"),
                    ).forEach { homes.add(it.resolve("Contents/Home")) }
                }
                children(directory).forEach { homes.add(it) }
                val source = homes.firstOrNull { matches(it, targetHash) }
                val module =
                    if (source != null) {
                        Files.newInputStream(source.resolve("jmods/jdk.hotspot.agent.jmod")).use {
                            it.readNBytes(MAX_MODULE_BYTES + 1).also { bytes ->
                                require(bytes.size <= MAX_MODULE_BYTES) { "Serviceability Agent module is too large." }
                            }
                        }
                    } else {
                        require(
                            property("IMPLEMENTOR") in setOf("Eclipse Adoptium", "AdoptOpenJDK") &&
                                property("OS_ARCH") in architectures,
                        ) {
                            "No matching Serviceability Agent is available for this Java distribution."
                        }
                        fetchModule(version, property("IMPLEMENTOR"))
                    }
                val staging = Files.createTempDirectory(directory, ".agent-")
                try {
                    val jar = ServiceabilityAgent.extract(module, staging)
                    check(
                        ServiceabilityAgent.matches(jar, version),
                    ) { "Downloaded SA module does not match the client." }
                    Files.writeString(staging.resolve("agent.sha256"), hex(sha256(jar)) + "\n")
                    if (Files.exists(destination)) removeDirectory(destination)
                    Files.move(staging, destination, StandardCopyOption.ATOMIC_MOVE)
                    return Environment(
                        home,
                        destination.resolve(jar.fileName),
                        mac || property("IMPLEMENTOR") == "AdoptOpenJDK",
                    )
                } finally {
                    if (Files.exists(staging)) removeDirectory(staging)
                }
            }
        }
    }

    private fun inspectRuntime(
        home: Path,
        properties: Properties,
    ) {
        val process =
            ProcessBuilder(home.resolve(javaExecutable).toString(), "-XshowSettings:properties", "-version")
                .redirectErrorStream(true)
                .start()
        val response = FutureTask { process.inputStream.readNBytes(16385) }
        Thread(response, "Observer runtime metadata").apply { isDaemon = true }.start()
        try {
            process.outputStream.close()
            val output =
                try {
                    response.get(5, TimeUnit.SECONDS)
                } catch (error: TimeoutException) {
                    throw IOException("Java runtime metadata request timed out.", error)
                } catch (error: ExecutionException) {
                    throw IOException("Cannot read Java runtime metadata.", error.cause)
                }
            if (!process.waitFor(1, TimeUnit.SECONDS) || process.exitValue() != 0) {
                throw IOException("Cannot identify the client's Java runtime.")
            }
            if (output.size > 16384) throw IOException("Java runtime metadata is too large.")
            val names =
                mapOf(
                    "java.runtime.version" to "JAVA_RUNTIME_VERSION",
                    "java.vendor" to "IMPLEMENTOR",
                    "os.arch" to "OS_ARCH",
                )
            for (line in String(output, Charsets.UTF_8).lineSequence()) {
                val name = line.substringBefore('=', "").trim()
                val property = names[name] ?: continue
                properties.setProperty(property, line.substringAfter('=').trim())
            }
        } finally {
            if (process.isAlive) process.destroyForcibly()
            response.cancel(true)
            process.inputStream.close()
        }
    }

    private fun lock(channel: FileChannel): FileLock {
        while (true) {
            try {
                channel.tryLock()?.let { return it }
            } catch (_: OverlappingFileLockException) {
                // Another observer in this JVM is provisioning the shared cache.
            }
            Thread.sleep(100)
        }
    }

    private fun cached(
        directory: Path,
        version: String,
    ): Boolean =
        try {
            val jar = directory.resolve("jdk.hotspot.agent.jar")
            val digest =
                Files.newInputStream(directory.resolve("agent.sha256")).use {
                    String(it.readNBytes(65), Charsets.US_ASCII).trim()
                }
            ServiceabilityAgent.matches(jar, version) && digest == hex(sha256(jar))
        } catch (_: IOException) {
            false
        }

    private fun fetchModule(
        version: String,
        implementor: String,
    ): ByteArray {
        val releaseVersion = version.removeSuffix("-LTS")
        val major = releaseVersion.substringBefore('.')
        val repository =
            if (implementor ==
                "AdoptOpenJDK"
            ) {
                "AdoptOpenJDK/openjdk$major-binaries"
            } else {
                "adoptium/temurin$major-binaries"
            }
        val url =
            "https://api.github.com/repos/$repository/releases/tags/" +
                URLEncoder.encode("jdk-$releaseVersion", "UTF-8")
        val release = ObjectMapper().readTree(get(url, 4 * 1024 * 1024))
        val name = "OpenJDK${major}U-jdk_x64_windows_hotspot_${releaseVersion.replace('+', '_')}.zip"
        // SA's Java module contains both Linux and Windows adapters. The custom memory
        // backend never loads its native debugger, so the small ZIP range works on Linux too.
        val asset =
            release.required("assets").singleOrNull { it.path("name").asText() == name }
                ?: throw IOException("Matching Serviceability Agent download is unavailable.")
        val size = asset.required("size").asLong()
        require(size in 1..512L * 1024 * 1024)
        try {
            return RemoteZip(http, request(asset.required("browser_download_url").asText()), size)
                .read("/jmods/jdk.hotspot.agent.jmod")
        } catch (_: RemoteZip.RangesUnavailable) {
            // Some HTTP proxies do not support ranges. Verify the full official archive before extracting one entry.
            val expected =
                asset
                    .path("digest")
                    .asText()
                    .takeIf { it.startsWith("sha256:") }
                    ?.removePrefix("sha256:")
                    ?: release.required("assets").single { it.path("name").asText() == "$name.sha256.txt" }.let {
                        String(get(it.required("browser_download_url").asText(), 4096), Charsets.US_ASCII)
                            .trim()
                            .substringBefore(' ')
                    }
            require(expected.matches(Regex("[0-9a-fA-F]{64}")))
            val archive = Files.createTempFile(directory, ".download-", ".zip")
            try {
                download(asset, archive, size, expected)
                return ZipFile(archive.toFile()).use { zip ->
                    val entry = zip.entries().asSequence().single { it.name.endsWith("/jmods/jdk.hotspot.agent.jmod") }
                    zip.getInputStream(entry).use { input ->
                        input.readNBytes(MAX_MODULE_BYTES + 1).also { require(it.size <= MAX_MODULE_BYTES) }
                    }
                }
            } finally {
                Files.deleteIfExists(archive)
            }
        }
    }

    private fun children(path: Path): List<Path> =
        if (Files.isDirectory(path)) {
            Files.list(path).use {
                it.filter(Files::isDirectory).limit(256).toList()
            }
        } else {
            emptyList()
        }

    private fun matches(
        home: Path,
        expected: ByteArray,
    ): Boolean =
        try {
            Files.isRegularFile(home.resolve(javaExecutable)) &&
                Files.isRegularFile(home.resolve("jmods/jdk.hotspot.agent.jmod")) &&
                sha256(home.resolve(jvmLibrary)).contentEquals(expected)
        } catch (_: IOException) {
            false
        }

    private fun request(url: String): Request {
        val uri = URI(url)
        require(uri.scheme == "https" && uri.host in listOf("api.github.com", "github.com")) {
            "Unexpected reader distribution URL."
        }
        return Request
            .Builder()
            .url(url)
            .header("User-Agent", "RSProx")
            .build()
    }

    private fun get(
        url: String,
        maximum: Int,
    ): ByteArray =
        http.newCall(request(url)).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Reader runtime request failed (${response.code}).")
            val bytes = checkNotNull(response.body).byteStream().readNBytes(maximum + 1)
            require(bytes.size <= maximum)
            bytes
        }

    private fun download(
        asset: JsonNode,
        path: Path,
        size: Long,
        expected: String,
    ) {
        val digest = MessageDigest.getInstance("SHA-256")
        http.newCall(request(asset.required("browser_download_url").asText())).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Reader runtime download failed (${response.code}).")
            checkNotNull(response.body).byteStream().use { input ->
                Files.newOutputStream(path).use { output ->
                    val buffer = ByteArray(65536)
                    var total = 0L
                    while (true) {
                        if (Thread.currentThread().isInterrupted) throw InterruptedException()
                        val length = input.read(buffer)
                        if (length < 0) break
                        total += length
                        require(total <= size)
                        output.write(buffer, 0, length)
                        digest.update(buffer, 0, length)
                    }
                    require(
                        total == size && digest.digest().joinToString("") { "%02x".format(it) }.equals(expected, true),
                    ) { "Reader runtime download failed verification." }
                }
            }
        }
    }

    private fun removeDirectory(path: Path) {
        check(path.toAbsolutePath().normalize().parent == directory) { "Invalid reader cache cleanup path." }
        Files.walk(path).use { paths -> paths.sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists) }
    }

    companion object {
        private const val MAX_MODULE_BYTES: Int = 32 * 1024 * 1024

        private fun hex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }

        fun sha256(path: Path): ByteArray {
            val digest = MessageDigest.getInstance("SHA-256")
            Files.newInputStream(path).use { input ->
                val buffer = ByteArray(65536)
                while (true) {
                    val length = input.read(buffer)
                    if (length < 0) break
                    digest.update(buffer, 0, length)
                }
            }
            return digest.digest()
        }
    }
}
