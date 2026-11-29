package net.rsprox.observer.linux

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

/** Read-only cross-process memory access. Short reads always fail. */
public object LinuxMemory {
    public fun read(
        pid: Int,
        address: Long,
        length: Int,
    ): ByteArray {
        require(length in 1..MAX_READ_BYTES)
        Memory(length.toLong()).use { bytes ->
            Memory(IOVEC_BYTES).use { local ->
                Memory(IOVEC_BYTES).use { remote ->
                    local.setPointer(0, bytes)
                    local.setLong(POINTER_BYTES, length.toLong())
                    remote.setPointer(0, Pointer(address))
                    remote.setLong(POINTER_BYTES, length.toLong())
                    val actual = libc.process_vm_readv(pid, local, 1, remote, 1, 0)
                    if (actual != length.toLong()) {
                        val error = Native.getLastError()
                        if (actual < 0 && error in setOf(1, 13)) throw IOException(permissionMessage())
                        throw IOException("Incomplete client memory read ($actual/$length, Linux error $error).")
                    }
                    return bytes.getByteArray(0, length)
                }
            }
        }
    }

    public fun uid(): Int = libc.getuid()

    public fun permissionMessage(): String {
        val scope =
            runCatching { Files.readString(Path.of("/proc/sys/kernel/yama/ptrace_scope")).trim() }.getOrNull()
        return "Linux denied client access. Run both applications as the same user and check ptrace permissions" +
            (scope?.let { " (Yama ptrace_scope=$it)." } ?: ".")
    }

    @Suppress("FunctionName")
    private interface LibC : Library {
        fun process_vm_readv(
            pid: Int,
            local: Pointer,
            localCount: Long,
            remote: Pointer,
            remoteCount: Long,
            flags: Long,
        ): Long

        fun getuid(): Int
    }

    private const val POINTER_BYTES = 8L
    private const val IOVEC_BYTES = 16L
    private const val MAX_READ_BYTES = 16 * 1024 * 1024
    private val libc: LibC by lazy { Native.load("c", LibC::class.java) }
}
