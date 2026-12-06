package net.rsprox.observer.linux.internal

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import net.rsprox.observer.linux.LinuxMemory
import java.io.IOException

internal object LinuxApi {
    interface LibC : Library {
        fun ptrace(
            request: Int,
            tid: Int,
            address: Pointer?,
            data: Pointer?,
        ): Long

        fun waitpid(
            pid: Int,
            status: IntByReference,
            options: Int,
        ): Int
    }

    class Failure(
        val code: Int,
        operation: String,
    ) : IOException(
            if (code == EPERM ||
                code == EACCES
            ) {
                LinuxMemory.permissionMessage()
            } else {
                "$operation failed (Linux error $code)."
            },
        )

    fun trace(
        request: Int,
        tid: Int,
        address: Long = 0,
        data: Long = 0,
    ): Long {
        Native.setLastError(0)
        val result = libc.ptrace(request, tid, Pointer.createConstant(address), Pointer.createConstant(data))
        val error = Native.getLastError()
        if (result == -1L && error != 0) throw Failure(error, "ptrace $request on thread $tid")
        return result
    }

    fun traceMemory(
        request: Int,
        tid: Int,
        data: Memory,
    ) = trace(request, tid, data = Pointer.nativeValue(data))

    fun debugRegister(
        tid: Int,
        index: Int,
    ): Long = trace(PEEKUSER, tid, DEBUG_REGISTERS_OFFSET + index * POINTER_BYTES)

    fun debugRegister(
        tid: Int,
        index: Int,
        value: Long,
    ) {
        trace(POKEUSER, tid, DEBUG_REGISTERS_OFFSET + index * POINTER_BYTES, value)
    }

    fun poll(): Event? {
        val pid = libc.waitpid(-1, waitStatus, WAIT_ALL_THREADS or WAIT_NO_HANG)
        if (pid < 0) {
            val code = Native.getLastError()
            if (code == EINTR || code == ECHILD) return null
            throw Failure(code, "waitpid")
        }
        return if (pid == 0) null else Event(pid, waitStatus.value)
    }

    data class Event(
        val tid: Int,
        val status: Int,
    ) {
        val stopped: Boolean get() = status and 255 == 127
        val signal: Int get() = status ushr 8 and 255
        val kind: Int get() = status ushr 16
    }

    /** Linux x86-64 user_regs_struct. Offsets are eight-byte register slots. */
    class Registers : AutoCloseable {
        val memory = Memory(REGISTER_COUNT * POINTER_BYTES)

        fun load(tid: Int) = traceMemory(GETREGS, tid, memory)

        fun apply(tid: Int) = traceMemory(SETREGS, tid, memory)

        operator fun get(index: Int): Long = memory.getLong(index * POINTER_BYTES)

        operator fun set(
            index: Int,
            value: Long,
        ) = memory.setLong(index * POINTER_BYTES, value)

        override fun close() = memory.close()
    }

    const val RAX = 10
    const val RCX = 11
    const val RDX = 12
    const val RSI = 13
    const val RDI = 14
    const val RIP = 16
    const val EFLAGS = 18
    const val RSP = 19
    const val SIGTRAP = 5
    const val ESRCH = 3
    const val EPERM = 1
    const val EACCES = 13
    const val PEEKUSER = 3
    const val POKEUSER = 6
    const val CONT = 7
    const val GETREGS = 12
    const val SETREGS = 13
    const val DETACH = 17
    const val GETEVENTMSG = 0x4201
    const val SEIZE = 0x4206
    const val INTERRUPT = 0x4207
    const val LISTEN = 0x4208
    const val TRACE_CLONE = 8L
    const val EVENT_CLONE = 3
    const val EVENT_STOP = 128
    const val RESUME_FLAG = 1L shl 16
    private const val EINTR = 4
    private const val ECHILD = 10
    private const val WAIT_ALL_THREADS = 0x40000000
    private const val WAIT_NO_HANG = 1
    private const val POINTER_BYTES = 8L
    private const val REGISTER_COUNT = 27

    // offsetof(struct user, u_debugreg), Linux x86-64 ABI (<sys/user.h>).
    private const val DEBUG_REGISTERS_OFFSET = 848L
    private val libc: LibC = Native.load("c", LibC::class.java)
    private val waitStatus = IntByReference()
}
