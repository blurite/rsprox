package net.rsprox.observer.internal.windows

import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.WString
import com.sun.jna.platform.win32.Win32Exception
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.LongByReference
import com.sun.jna.ptr.PointerByReference
import com.sun.jna.win32.StdCallLibrary
import net.rsprox.observer.ProcessIdentity
import java.io.IOException
import java.nio.file.Path
import java.time.Instant

@Suppress("FunctionName")
internal interface WindowsKernel : StdCallLibrary {
    fun OpenProcess(
        access: Int,
        inherit: Boolean,
        pid: Int,
    ): Pointer?

    fun OpenThread(
        access: Int,
        inherit: Boolean,
        tid: Int,
    ): Pointer?

    fun CloseHandle(handle: Pointer): Boolean

    fun GetCurrentProcess(): Pointer

    fun GetCurrentThreadId(): Int

    fun GetProcessHandleCount(
        process: Pointer,
        count: IntByReference,
    ): Boolean

    fun WaitForSingleObject(
        handle: Pointer,
        milliseconds: Int,
    ): Int

    fun K32EnumProcesses(
        processes: IntArray,
        bytes: Int,
        needed: IntByReference,
    ): Boolean

    fun QueryFullProcessImageNameW(
        process: Pointer,
        flags: Int,
        path: CharArray,
        length: IntByReference,
    ): Boolean

    fun GetProcessTimes(
        process: Pointer,
        created: LongByReference,
        exited: LongByReference,
        kernel: LongByReference,
        user: LongByReference,
    ): Boolean

    fun K32EnumProcessModulesEx(
        process: Pointer,
        modules: LongArray,
        bytes: Int,
        needed: IntByReference,
        filter: Int,
    ): Boolean

    fun K32GetModuleFileNameExW(
        process: Pointer,
        module: Pointer,
        path: CharArray,
        length: Int,
    ): Int

    fun ReadProcessMemory(
        process: Pointer,
        address: Pointer,
        destination: Pointer,
        length: Long,
        transferred: LongByReference,
    ): Boolean

    fun LocalFree(pointer: Pointer): Pointer?

    fun DebugActiveProcess(pid: Int): Boolean

    fun DebugActiveProcessStop(pid: Int): Boolean

    fun DebugSetProcessKillOnExit(kill: Boolean): Boolean

    fun DebugBreakProcess(process: Pointer): Boolean

    fun WaitForDebugEvent(
        event: Pointer,
        milliseconds: Int,
    ): Boolean

    fun ContinueDebugEvent(
        pid: Int,
        tid: Int,
        status: Int,
    ): Boolean

    fun GetThreadContext(
        thread: Pointer,
        context: Pointer,
    ): Boolean

    fun SetThreadContext(
        thread: Pointer,
        context: Pointer,
    ): Boolean

    fun GetProcAddress(
        module: Pointer,
        name: String,
    ): Pointer?

    fun GetModuleHandleW(name: WString): Pointer?

    fun GetFinalPathNameByHandleW(
        handle: Pointer,
        path: CharArray,
        length: Int,
        flags: Int,
    ): Int
}

@Suppress("FunctionName")
internal interface WindowsNt : StdCallLibrary {
    fun NtQueryInformationProcess(
        process: Pointer,
        type: Int,
        buffer: Pointer?,
        length: Int,
        needed: IntByReference,
    ): Int
}

@Suppress("FunctionName")
internal interface WindowsShell : StdCallLibrary {
    fun CommandLineToArgvW(
        command: WString,
        count: IntByReference,
    ): Pointer?
}

@Suppress("FunctionName")
internal interface WindowsSecurity : StdCallLibrary {
    fun OpenProcessToken(
        process: Pointer,
        access: Int,
        token: PointerByReference,
    ): Boolean

    fun GetTokenInformation(
        token: Pointer,
        type: Int,
        buffer: Pointer?,
        length: Int,
        needed: IntByReference,
    ): Boolean

    fun GetLengthSid(sid: Pointer): Int
}

internal object WindowsApi {
    val kernel: WindowsKernel = Native.load("kernel32", WindowsKernel::class.java)
    val nt: WindowsNt = Native.load("ntdll", WindowsNt::class.java)
    private val shell: WindowsShell = Native.load("shell32", WindowsShell::class.java)
    private val security: WindowsSecurity = Native.load("advapi32", WindowsSecurity::class.java)

    fun check(
        success: Boolean,
        operation: String,
    ) {
        if (!success) {
            val code = Native.getLastError()
            throw IOException(
                "$operation failed (Windows error $code).",
                Win32Exception(code),
            )
        }
    }

    fun identity(
        handle: Pointer,
        pid: Long,
    ): ProcessIdentity {
        val created = LongByReference()
        check(
            kernel.GetProcessTimes(handle, created, LongByReference(), LongByReference(), LongByReference()),
            "GetProcessTimes",
        )
        val ticks = created.value
        val started = Instant.ofEpochSecond(ticks / 10_000_000L - 11_644_473_600L, (ticks % 10_000_000L) * 100L)
        return ProcessIdentity(pid, started)
    }

    fun owner(handle: Pointer): ByteArray {
        val token = PointerByReference()
        check(security.OpenProcessToken(handle, 8, token), "OpenProcessToken")
        try {
            val needed = IntByReference()
            security.GetTokenInformation(token.value, 1, null, 0, needed)
            if (needed.value !in 1..65536) throw IOException("Invalid process token length.")
            Memory(needed.value.toLong()).use { buffer ->
                check(security.GetTokenInformation(token.value, 1, buffer, needed.value, needed), "GetTokenInformation")
                val sid = buffer.getPointer(0)
                val length = security.GetLengthSid(sid)
                if (length !in 8..1024) throw IOException("Invalid owner SID.")
                return sid.getByteArray(0, length)
            }
        } finally {
            kernel.CloseHandle(token.value)
        }
    }

    fun commandLine(handle: Pointer): List<String> {
        val needed = IntByReference()
        nt.NtQueryInformationProcess(handle, 60, null, 0, needed)
        if (needed.value !in 16..1024 * 1024) throw IOException("Process command line is unavailable.")
        Memory(needed.value.toLong()).use { buffer ->
            val status = nt.NtQueryInformationProcess(handle, 60, buffer, needed.value, needed)
            if (status < 0) throw IOException("Process command-line query failed (${status.toUInt()}).")
            val length = buffer.getShort(0).toInt() and 65535
            val address = Pointer.nativeValue(buffer.getPointer(8))
            val offset = address - Pointer.nativeValue(buffer)
            if (length and 1 != 0 ||
                offset < 16 ||
                offset + length > buffer.size()
            ) {
                throw IOException("Invalid process command line.")
            }
            return splitCommandLine(String(buffer.getByteArray(offset, length), Charsets.UTF_16LE))
        }
    }

    fun splitCommandLine(command: String): List<String> {
        val count = IntByReference()
        val pointer =
            shell.CommandLineToArgvW(WString(command), count) ?: throw IOException("Unable to parse command line.")
        try {
            if (count.value !in 1..65536) throw IOException("Invalid command-line argument count.")
            return List(count.value) { pointer.getPointer(it * Native.POINTER_SIZE.toLong()).getWideString(0) }
        } finally {
            kernel.LocalFree(pointer)
        }
    }

    fun parentPid(handle: Pointer): Long =
        Memory(48).use { buffer ->
            val status = nt.NtQueryInformationProcess(handle, 0, buffer, 48, IntByReference())
            if (status < 0) throw IOException("Unable to identify process parent.")
            buffer.getLong(40)
        }

    fun jvmLibrary(handle: Pointer): Path? {
        val modules = LongArray(2048)
        val needed = IntByReference()
        check(kernel.K32EnumProcessModulesEx(handle, modules, modules.size * 8, needed, 2), "K32EnumProcessModulesEx")
        if (needed.value > modules.size * 8) throw IOException("Too many process modules.")
        val path = CharArray(32768)
        for (index in 0 until needed.value / 8) {
            val length = kernel.K32GetModuleFileNameExW(handle, Pointer(modules[index]), path, path.size)
            if (length <= 0) continue
            val name = String(path, 0, length)
            if (name.endsWith("\\jvm.dll", true)) return Path.of(name)
        }
        return null
    }
}
