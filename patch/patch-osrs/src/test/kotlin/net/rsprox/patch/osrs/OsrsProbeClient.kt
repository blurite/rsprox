package net.rsprox.patch.osrs

import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.platform.win32.Kernel32
import com.sun.jna.platform.win32.Win32Exception
import com.sun.jna.platform.win32.WinBase.PROCESS_INFORMATION
import com.sun.jna.platform.win32.WinBase.STARTUPINFO
import com.sun.jna.platform.win32.WinDef.DWORD
import com.sun.jna.platform.win32.WinNT.HANDLE
import com.sun.jna.ptr.IntByReference
import com.sun.jna.win32.StdCallLibrary
import com.sun.jna.win32.W32APIOptions
import java.nio.file.Path
import java.util.UUID
import java.util.concurrent.TimeUnit

internal interface OsrsProbeClient : AutoCloseable {
    fun status(): String
}

internal fun startOsrsProbeClient(
    platform: OsrsPlatform,
    executable: Path,
    work: Path,
): OsrsProbeClient {
    val builder =
        ProcessBuilder(executable.toAbsolutePath().toString())
            .directory(work.toFile())
            .redirectOutput(ProcessBuilder.Redirect.DISCARD)
            .redirectError(ProcessBuilder.Redirect.DISCARD)
    builder.environment().keys.removeIf {
        it.startsWith("JX_", ignoreCase = true) || it.startsWith("JAGEX_", ignoreCase = true)
    }
    if (platform == OsrsPlatform.WINDOWS) {
        return WindowsOsrsProbeClient.start(executable, work, builder.environment())
    }
    val process = builder.start()
    return object : OsrsProbeClient {
        override fun status(): String = if (process.isAlive) "running" else "exited ${process.exitValue()}"

        override fun close() {
            if (process.isAlive) process.destroyForcibly()
            check(process.waitFor(5, TimeUnit.SECONDS)) { "The native test client is still running" }
        }
    }
}

private class WindowsOsrsProbeClient(
    private val process: HANDLE,
    private val desktop: HANDLE,
) : OsrsProbeClient {
    override fun status(): String {
        if (kernel.WaitForSingleObject(process, 0) == WAIT_TIMEOUT) return "running"
        val exit = IntByReference()
        win32Check(kernel.GetExitCodeProcess(process, exit))
        return "exited ${exit.value}"
    }

    override fun close() {
        try {
            if (kernel.WaitForSingleObject(process, 0) == WAIT_TIMEOUT) {
                if (!kernel.TerminateProcess(process, 1)) {
                    win32Check(kernel.WaitForSingleObject(process, 0) == WAIT_OBJECT_0)
                }
                check(kernel.WaitForSingleObject(process, 5000) == WAIT_OBJECT_0) {
                    "The native test client is still running"
                }
            }
        } finally {
            kernel.CloseHandle(process)
            win32Check(desktops.CloseDesktop(desktop))
        }
    }

    @Suppress("ktlint:standard:function-naming")
    private interface DesktopApi : StdCallLibrary {
        fun GetThreadDesktop(threadId: Int): HANDLE

        fun SetThreadDesktop(desktop: HANDLE): Boolean

        fun CreateDesktop(
            name: String,
            device: Pointer?,
            mode: Pointer?,
            flags: Int,
            access: Int,
            security: Pointer?,
        ): HANDLE?

        fun CloseDesktop(desktop: HANDLE): Boolean
    }

    companion object {
        private val kernel = Kernel32.INSTANCE
        private val desktops = Native.load("user32", DesktopApi::class.java, W32APIOptions.UNICODE_OPTIONS)
        private const val DESKTOP_CREATEWINDOW = 0x0002
        private const val CREATE_UNICODE_ENVIRONMENT = 0x0400
        private const val WAIT_OBJECT_0 = 0
        private const val WAIT_TIMEOUT = 258

        fun start(
            executable: Path,
            work: Path,
            env: Map<String, String>,
        ): WindowsOsrsProbeClient {
            val name = "RSProxProbe-${UUID.randomUUID()}"
            val previousDesktop = desktops.GetThreadDesktop(kernel.GetCurrentThreadId())
            val desktop =
                desktops.CreateDesktop(name, null, null, 0, DESKTOP_CREATEWINDOW, null)
                    ?: throw Win32Exception(kernel.GetLastError())
            try {
                win32Check(desktops.SetThreadDesktop(previousDesktop))
                val startup = STARTUPINFO().apply { lpDesktop = name }
                val process = PROCESS_INFORMATION()
                val block =
                    env
                        .toSortedMap(String.CASE_INSENSITIVE_ORDER)
                        .entries
                        .joinToString(separator = "\u0000", postfix = "\u0000\u0000") { (key, value) -> "$key=$value" }
                        .toByteArray(Charsets.UTF_16LE)
                Memory(block.size.toLong()).use { environment ->
                    environment.write(0, block, 0, block.size)
                    win32Check(
                        kernel.CreateProcessW(
                            executable.toAbsolutePath().toString(),
                            null,
                            null,
                            null,
                            false,
                            DWORD(CREATE_UNICODE_ENVIRONMENT.toLong()),
                            environment,
                            work.toAbsolutePath().toString(),
                            startup,
                            process,
                        ),
                    )
                }
                kernel.CloseHandle(process.hThread)
                return WindowsOsrsProbeClient(process.hProcess, desktop)
            } catch (failure: Throwable) {
                if (!desktops.CloseDesktop(desktop)) failure.addSuppressed(Win32Exception(kernel.GetLastError()))
                throw failure
            }
        }

        private fun win32Check(ok: Boolean) {
            if (!ok) throw Win32Exception(kernel.GetLastError())
        }
    }
}
