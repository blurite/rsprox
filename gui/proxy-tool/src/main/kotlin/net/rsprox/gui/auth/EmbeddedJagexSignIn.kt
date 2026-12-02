package net.rsprox.gui.auth

import net.rsprox.proxy.util.OperatingSystem
import net.rsprox.proxy.util.getOperatingSystem
import java.io.File
import java.io.IOException
import java.net.URI
import java.net.URL
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

internal object EmbeddedJagexSignIn {
    class StartupFailure(
        message: String,
    ) : IOException(message)

    fun requestCallback(
        authorizationUri: URI,
        state: String,
    ): URI? {
        val os = getOperatingSystem()
        val platform =
            when (os) {
                OperatingSystem.WINDOWS -> "win32.win32"
                OperatingSystem.MAC -> "cocoa.macosx"
                OperatingSystem.UNIX -> "gtk.linux"
                OperatingSystem.SOLARIS -> throw StartupFailure("The sign-in window is unavailable on this platform.")
            }
        val architecture =
            when (val arch = System.getProperty("os.arch")) {
                "amd64", "x86_64" -> "x86_64"
                "arm64", "aarch64" -> "aarch64"
                else -> arch
            }
        val helper =
            browserResource("sign-in.jar.resource")
                ?: throw StartupFailure("The sign-in files are missing. Run the Gradle :proxy task to build them.")
        val browser =
            browserResource("$platform.$architecture.jar.resource")
                ?: throw StartupFailure("The embedded browser files are unavailable for $platform $architecture.")
        val directory = Files.createTempDirectory("rsprox-jagex-")
        val browserPath = directory.resolve("browser.jar")
        val helperPath = directory.resolve("sign-in.jar")
        try {
            browser.openStream().use { Files.copy(it, browserPath, StandardCopyOption.REPLACE_EXISTING) }
            helper.openStream().use { Files.copy(it, helperPath, StandardCopyOption.REPLACE_EXISTING) }
            val javaCommand = if (os == OperatingSystem.WINDOWS) "javaw.exe" else "java"
            val java = Path.of(System.getProperty("java.home"), "bin", javaCommand)
            val command =
                buildList {
                    add(java.toString())
                    if (os == OperatingSystem.MAC) add("-XstartOnFirstThread")
                    add("-cp")
                    add("$helperPath${File.pathSeparator}$browserPath")
                    add("net.rsprox.gui.auth.JagexSignInWindow")
                }
            val process = ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.DISCARD).start()
            try {
                process.outputStream.bufferedWriter().use { writer ->
                    writer.write(authorizationUri.toASCIIString())
                    writer.newLine()
                    writer.write(state)
                    writer.newLine()
                }
                val callback =
                    process.inputStream.bufferedReader().useLines { lines ->
                        lines.lastOrNull { it.startsWith("callback:") }?.removePrefix("callback:")
                    }
                return when (val exitCode = process.waitFor()) {
                    0 -> URI(checkNotNull(callback) { "Missing Jagex sign-in callback" })
                    2 -> null
                    else -> throw StartupFailure("The sign-in window exited with code $exitCode.")
                }
            } finally {
                if (process.isAlive) process.destroyForcibly()
            }
        } finally {
            for (file in listOf(helperPath, browserPath, directory)) {
                try {
                    Files.deleteIfExists(file)
                } catch (_: IOException) {
                    file.toFile().deleteOnExit()
                }
            }
        }
    }

    private fun browserResource(name: String): URL? {
        javaClass.getResource("browser/$name")?.let { return it }

        // IntelliJ's own build generates classes in out and skips Gradle's processResources task.
        val source = javaClass.protectionDomain.codeSource?.location ?: return null
        if (source.protocol != "file") return null
        val classes = Path.of(source.toURI())
        val intellijOutput = Path.of("out", "production", "classes")
        if (!classes.endsWith(intellijOutput)) return null
        val module = classes.parent.parent.parent
        val resource = module.resolve("build/resources/main/net/rsprox/gui/auth/browser").resolve(name)
        return resource.takeIf(Files::isRegularFile)?.toUri()?.toURL()
    }
}
