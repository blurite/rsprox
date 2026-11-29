package net.rsprox.gui.linux

import net.rsprox.observer.linux.LinuxPtracePolicy
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit

/** Runs one fixed command, only after the user requests desktop administrator authorization. */
internal class LinuxPermissionAuthorization {
    private val pkexec = systemTool("/usr/bin/pkexec", "/bin/pkexec")
    private val sysctl = systemTool("/usr/sbin/sysctl", "/sbin/sysctl", "/usr/bin/sysctl", "/bin/sysctl")
    private val shell = systemTool("/bin/sh", "/usr/bin/sh")
    val available: Boolean get() = pkexec != null && sysctl != null && shell != null

    fun enable(permanent: Boolean): Boolean {
        val scope = LinuxPtracePolicy.read()
        if (scope == LinuxPtracePolicy.CLASSIC && !permanent) return true
        require(scope in setOf(LinuxPtracePolicy.CLASSIC, LinuxPtracePolicy.RESTRICTED, LinuxPtracePolicy.ADMIN_ONLY)) {
            "This kernel policy cannot be changed here. Check the current ptrace setting."
        }
        val authorizer = pkexec ?: throw IOException("Desktop authorization is unavailable. Use the terminal command.")
        val command = sysctl ?: throw IOException("The sysctl program is unavailable. Use the terminal command.")
        val arguments =
            if (permanent) {
                listOf(
                    checkNotNull(shell).toString(),
                    "-c",
                    LinuxPermissionCommands.permanentScript,
                    "rsprox-enable-capture",
                    command.toString(),
                )
            } else {
                listOf(command.toString(), "-w", LinuxPermissionCommands.SETTING)
            }
        val process =
            ProcessBuilder(
                listOf(authorizer.toString(), "--disable-internal-agent") + arguments,
            ).redirectErrorStream(true)
                .start()
        process.outputStream.close()
        val output = FutureTask { process.inputStream.readNBytes(MAX_OUTPUT_BYTES) }
        Thread(output, "Linux permission authorization output").apply { isDaemon = true }.start()
        try {
            if (!process.waitFor(AUTHORIZATION_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                throw IOException("Authorization timed out. You can retry or use the terminal command.")
            }
            val detail = String(output.get(2, TimeUnit.SECONDS), Charsets.UTF_8).trim()
            if (process.exitValue() == 0 && LinuxPtracePolicy.read() == LinuxPtracePolicy.CLASSIC) return true
            if (process.exitValue() == AUTHORIZATION_CANCELLED) return false
            throw IOException(
                "Authorization could not be completed. Use the terminal command below." +
                    if (detail.isBlank()) "" else "\n\n${detail.take(MAX_ERROR_CHARACTERS)}",
            )
        } finally {
            if (process.isAlive) process.destroy()
            process.inputStream.close()
            output.cancel(true)
        }
    }

    private fun systemTool(vararg paths: String): Path? =
        paths.map(Path::of).firstOrNull { Files.isRegularFile(it) && Files.isExecutable(it) }

    private companion object {
        const val AUTHORIZATION_CANCELLED = 126
        const val AUTHORIZATION_TIMEOUT_SECONDS = 120L
        const val MAX_OUTPUT_BYTES = 8192
        const val MAX_ERROR_CHARACTERS = 1024
    }
}
