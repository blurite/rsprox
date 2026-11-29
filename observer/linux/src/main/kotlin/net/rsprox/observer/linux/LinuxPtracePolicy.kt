package net.rsprox.observer.linux

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

/** Reading the kernel policy requires no elevated privileges. */
public object LinuxPtracePolicy {
    public const val KEY: String = "kernel.yama.ptrace_scope"
    public const val CLASSIC: Int = 0
    public const val RESTRICTED: Int = 1
    public const val ADMIN_ONLY: Int = 2
    public const val LOCKED: Int = 3

    public fun read(): Int? =
        runCatching { Files.readString(Path.of("/proc/sys/kernel/yama/ptrace_scope")).trim().toInt() }.getOrNull()

    public fun message(scope: Int?): String =
        "Linux denied client access. Run both applications as the same user and check ptrace permissions" +
            (scope?.let { " (Yama ptrace_scope=$it)." } ?: ".")
}

/** An actual denied read, distinct from merely detecting a restrictive policy value. */
public class LinuxPermissionException(
    public val ptraceScope: Int? = LinuxPtracePolicy.read(),
    cause: Throwable? = null,
) : IOException(LinuxPtracePolicy.message(ptraceScope), cause)
