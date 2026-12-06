package net.rsprox.observer.linux

import java.io.IOException
import java.nio.file.AccessDeniedException
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.time.Instant

/** Linux identities include the kernel start counter, independent of wall-clock adjustments. */
public object LinuxProcesses {
    public data class Process(
        public val pid: Int,
        public val parentPid: Long,
        public val startTicks: Long,
        public val startedAt: Instant,
        public val uid: Int,
        public val executable: Path,
    )

    public data class Module(
        public val base: Long,
        public val path: Path,
    )

    public fun inspect(pid: Int): Process =
        try {
            inspectProcess(pid)
        } catch (error: AccessDeniedException) {
            throw LinuxPermissionException(cause = error)
        }

    private fun inspectProcess(pid: Int): Process {
        val directory = Path.of("/proc/$pid")
        val before = startTicks(pid)
        val fields =
            Files
                .readString(directory.resolve("stat"))
                .substringAfterLast(')')
                .trim()
                .split(' ')
        val startedAt =
            ProcessHandle
                .of(pid.toLong())
                .orElseThrow()
                .info()
                .startInstant()
                .orElseThrow()
        val result =
            Process(
                pid,
                fields[1].toLong(),
                before,
                startedAt,
                Files.getAttribute(directory, "unix:uid") as Int,
                Files.readSymbolicLink(directory.resolve("exe")),
            )
        if (startTicks(pid) != before) throw IOException("Client process identity changed.")
        return result
    }

    public fun startTicks(pid: Int): Long =
        Files
            .readString(Path.of("/proc/$pid/stat"))
            .substringAfterLast(')')
            .trim()
            .split(' ')[19]
            .toLong()

    public fun arguments(pid: Int): List<String> {
        val bytes = Files.newInputStream(Path.of("/proc/$pid/cmdline")).use { it.readNBytes(MAX_COMMAND_BYTES + 1) }
        require(bytes.size <= MAX_COMMAND_BYTES) { "Client command line is too large." }
        return String(bytes, Charsets.UTF_8).split('\u0000').filter(String::isNotEmpty)
    }

    /** The zero-file-offset mapping is the base used by executable-relative capture plans. */
    public fun executableBase(pid: Int): Long {
        val executable = Files.readSymbolicLink(Path.of("/proc/$pid/exe")).toString()
        try {
            Files.lines(Path.of("/proc/$pid/maps")).use { lines ->
                val iterator = lines.iterator()
                while (iterator.hasNext()) {
                    val fields = iterator.next().trim().split(Regex("\\s+"), limit = 6)
                    if (fields.size == 6 && fields[2].toLong(16) == 0L && fields[5] == executable) {
                        return fields[0].substringBefore('-').toLong(16)
                    }
                }
            }
        } catch (error: AccessDeniedException) {
            throw LinuxPermissionException(cause = error)
        }
        throw IOException("Client executable mapping is unavailable.")
    }

    public fun module(
        pid: Int,
        name: String,
    ): Module = module(pid.toString(), name)

    public fun module(
        process: String,
        name: String,
    ): Module =
        try {
            findModule(process, name)
        } catch (error: AccessDeniedException) {
            throw LinuxPermissionException(cause = error)
        }

    private fun findModule(
        process: String,
        name: String,
    ): Module {
        Files.lines(Path.of("/proc/$process/maps")).use { lines ->
            val iterator = lines.iterator()
            while (iterator.hasNext()) {
                val fields = iterator.next().trim().split(Regex("\\s+"), limit = 6)
                if (fields.size != 6 || fields[2].toLong(16) != 0L || !fields[5].endsWith("/$name")) continue
                return Module(fields[0].substringBefore('-').toLong(16), Path.of(fields[5]))
            }
        }
        throw IOException("Client module $name is unavailable.")
    }

    public fun sha256(path: Path): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        Files.newInputStream(path).use { input ->
            val buffer = ByteArray(65536)
            while (true) {
                if (Thread.currentThread().isInterrupted) throw InterruptedException()
                val size = input.read(buffer)
                if (size < 0) break
                digest.update(buffer, 0, size)
            }
        }
        return digest.digest()
    }

    private const val MAX_COMMAND_BYTES = 1024 * 1024
}
