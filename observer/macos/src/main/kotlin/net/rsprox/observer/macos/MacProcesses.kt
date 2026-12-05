package net.rsprox.observer.macos

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.LongByReference
import java.io.IOException
import java.nio.file.Path
import java.time.Instant

/** libproc metadata is available before capture setup. Environment values are never copied to the Java heap. */
public object MacProcesses {
    private const val PROC_PIDTBSDINFO = 3
    private const val BSD_INFO_BYTES = 136L
    private const val CTL_KERN = 1
    private const val KERN_PROCARGS2 = 49
    private const val KERN_ARGMAX = 8
    private const val MAX_ARGUMENT_BYTES = 2 * 1024 * 1024

    @Suppress("ktlint:standard:function-naming")
    private interface Api : Library {
        fun proc_pidinfo(
            pid: Int,
            flavor: Int,
            argument: Long,
            buffer: Pointer,
            size: Int,
        ): Int

        fun proc_pidpath(
            pid: Int,
            buffer: Pointer,
            size: Int,
        ): Int

        fun sysctl(
            name: IntArray,
            length: Int,
            old: Pointer?,
            size: LongByReference,
            value: Pointer?,
            valueSize: Long,
        ): Int

        fun getuid(): Int
    }

    private val api: Api by lazy { Native.load("System", Api::class.java) }
    private val argumentLimit: Int by lazy {
        Memory(Int.SIZE_BYTES.toLong()).use { value ->
            val size = LongByReference(value.size())
            if (api.sysctl(intArrayOf(CTL_KERN, KERN_ARGMAX), 2, value, size, null, 0) != 0) {
                throw IOException("macOS argument size is unavailable.")
            }
            value.getInt(0).also { require(it in 4..MAX_ARGUMENT_BYTES) }
        }
    }

    public data class Process(
        public val pid: Int,
        public val parentPid: Long,
        public val uid: Int,
        public val startedAt: Instant,
        public val executable: Path,
    ) {
        public val identity: Long get() = startedAt.epochSecond * 1_000_000 + startedAt.nano / 1000

        public fun sameInstance(other: Process): Boolean =
            pid == other.pid && uid == other.uid && startedAt == other.startedAt && executable == other.executable
    }

    public fun uid(): Int = api.getuid()

    public fun inspect(pid: Int): Process =
        Memory(BSD_INFO_BYTES).use { info ->
            if (api.proc_pidinfo(pid, PROC_PIDTBSDINFO, 0, info, info.size().toInt()) != info.size().toInt()) {
                throw IOException("The client process has closed.")
            }
            val start = Instant.ofEpochSecond(info.getLong(120), info.getLong(128) * 1000)
            Memory(4096).use { path ->
                if (api.proc_pidpath(pid, path, path.size().toInt()) <=
                    0
                ) {
                    throw IOException("Client executable is unavailable.")
                }
                Process(
                    pid,
                    Integer.toUnsignedLong(info.getInt(16)),
                    info.getInt(20),
                    start,
                    Path.of(path.getString(0)),
                )
            }
        }

    public fun arguments(pid: Int): List<String> {
        val size = LongByReference(argumentLimit.toLong())
        return Memory(size.value).use { memory ->
            if (api.sysctl(intArrayOf(CTL_KERN, KERN_PROCARGS2, pid), 3, memory, size, null, 0) != 0) {
                throw IOException("Client arguments are unavailable.")
            }
            require(size.value in 5..MAX_ARGUMENT_BYTES.toLong())
            val count = memory.getInt(0)
            require(count in 1..16_384)
            var offset = 4L
            try {
                while (offset < size.value && memory.getByte(offset) != 0.toByte()) offset++ // executable path
                while (offset < size.value && memory.getByte(offset) == 0.toByte()) offset++
                List(count) {
                    val start = offset
                    while (offset < size.value && memory.getByte(offset) != 0.toByte()) offset++
                    require(offset < size.value) { "Truncated client arguments." }
                    String(memory.getByteArray(start, (offset++ - start).toInt()), Charsets.UTF_8)
                }
            } finally {
                // KERN_PROCARGS2 also returns environment storage. Never copy it to the Java heap.
                memory.clear()
            }
        }
    }

    public fun isRuneLite(process: Process): Boolean {
        val name = process.executable.fileName.toString()
        if (name == "RuneLite" && process.executable.toString().contains("/RuneLite.app/Contents/MacOS/")) return true
        return name == "java" &&
            arguments(process.pid).any {
                it == "net.runelite.client.RuneLite" || it == "net.runelite.launcher.Launcher"
            }
    }

    public fun isHdos(
        process: Process,
        arguments: List<String>,
    ): Boolean =
        process.executable.endsWith("HDOS.app/Contents/MacOS/HDOS") ||
            (
                process.executable.fileName.toString() == "java" &&
                    arguments.any { it == "hdos.Main" || it == "hdos.Launcher" }
            )

    public fun isNativeOsrs(process: Process): Boolean =
        process.executable.endsWith("osclient.app/Contents/MacOS/osclient")

    public fun isNativeRs3(process: Process): Boolean = process.executable.fileName.toString() == "rs2client"

    internal fun supportsCapture(process: Process): Boolean =
        isNativeOsrs(process) ||
            isNativeRs3(process) ||
            isRuneLite(process) ||
            isHdos(
                process,
                if (process.executable.fileName.toString() ==
                    "java"
                ) {
                    arguments(process.pid)
                } else {
                    emptyList()
                },
            )
}
