@file:Suppress("JAVA_MODULE_DOES_NOT_EXPORT_PACKAGE")

package net.rsprox.observer.reader

import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.platform.win32.Kernel32
import com.sun.jna.platform.win32.Psapi
import com.sun.jna.platform.win32.WinDef
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.LongByReference
import com.sun.jna.win32.StdCallLibrary
import sun.jvm.hotspot.debugger.Address
import sun.jvm.hotspot.debugger.DebuggerException
import sun.jvm.hotspot.debugger.ReadResult
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest

/** Read-only SA backend. The parent owns debugging; this process never attaches a debugger. */
internal class ProcessMemory(
    pid: Int,
    expectedFileTime: Long,
) : ReadOnlyDebugger() {
    private val process =
        Kernel32.INSTANCE.OpenProcess(0x410, false, pid)
            ?: throw IOException("Cannot open client memory (Windows error ${Native.getLastError()}).")
    private val localJvm: WinDef.HMODULE
    private val localBase: Long
    private val targetBase: Long
    private var closed = false

    init {
        try {
            val created = LongByReference()
            val valid =
                kernel.GetProcessTimes(
                    process.pointer,
                    created,
                    LongByReference(),
                    LongByReference(),
                    LongByReference(),
                )
            if (!valid || created.value != expectedFileTime) throw IOException("Client process identity changed.")
            localJvm = Kernel32.INSTANCE.GetModuleHandle("jvm.dll")
                ?: throw IOException("Reader JVM module is unavailable.")
            localBase = Pointer.nativeValue(localJvm.pointer)
            val modules = arrayOfNulls<WinDef.HMODULE>(2048)
            val needed = IntByReference()
            if (!Psapi.INSTANCE.EnumProcessModules(process, modules, modules.size * Native.POINTER_SIZE, needed) ||
                needed.value > modules.size * Native.POINTER_SIZE
            ) {
                throw IOException("Cannot enumerate client modules.")
            }
            var found = 0L
            var target: Path? = null
            val path = CharArray(32768)
            for (index in 0 until needed.value / Native.POINTER_SIZE) {
                val module = modules[index] ?: continue
                val length = Psapi.INSTANCE.GetModuleFileNameExW(process, module, path, path.size)
                if (length <= 0) continue
                val name = String(path, 0, length)
                if (name.endsWith("\\jvm.dll", ignoreCase = true)) {
                    found = Pointer.nativeValue(module.pointer)
                    target = Path.of(name)
                    break
                }
            }
            if (found == 0L || target == null) throw IOException("Client JVM module is unavailable.")
            targetBase = found
            val length =
                Psapi.INSTANCE.GetModuleFileNameExW(
                    Kernel32.INSTANCE.GetCurrentProcess(),
                    localJvm,
                    path,
                    path.size,
                )
            if (length <= 0 || !hash(Path.of(String(path, 0, length))).contentEquals(hash(target))) {
                throw IOException("Reader and client JVM binaries do not match.")
            }
        } catch (error: Exception) {
            Kernel32.INSTANCE.CloseHandle(process)
            throw error
        }
    }

    @Synchronized
    fun invalidate() {
        clearCache()
    }

    @Synchronized
    override fun lookup(
        objectName: String?,
        symbol: String,
    ): Address? {
        val address = kernel.GetProcAddress(localJvm.pointer, symbol) ?: return null
        return newAddress(targetBase + Pointer.nativeValue(address) - localBase)
    }

    @Synchronized
    override fun readBytesFromProcess(
        address: Long,
        count: Long,
    ): ReadResult {
        if (count <= 0 || count > 16 * 1024 * 1024) throw DebuggerException("Invalid memory read length.")
        Memory(count).use { buffer ->
            val actual = LongByReference()
            if (!kernel.ReadProcessMemory(process.pointer, Pointer(address), buffer, count, actual) ||
                actual.value != count
            ) {
                return ReadResult(address + actual.value)
            }
            return ReadResult(buffer.getByteArray(0, count.toInt()))
        }
    }

    override fun writeBytesToProcess(
        address: Long,
        count: Long,
        bytes: ByteArray,
    ): Nothing {
        throw UnsupportedOperationException("The observer memory backend is read-only.")
    }

    @Synchronized
    override fun detach(): Boolean {
        if (closed) return true
        closed = true
        return Kernel32.INSTANCE.CloseHandle(process)
    }

    private fun hash(path: Path): ByteArray {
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

    // Names intentionally match the exported Windows functions used by JNA.
    @Suppress("FunctionName")
    interface Kernel : StdCallLibrary {
        fun GetProcAddress(
            module: Pointer,
            name: String,
        ): Pointer?

        fun ReadProcessMemory(
            process: Pointer,
            address: Pointer,
            buffer: Pointer,
            count: Long,
            actual: LongByReference,
        ): Boolean

        fun GetProcessTimes(
            process: Pointer,
            created: LongByReference,
            exited: LongByReference,
            kernel: LongByReference,
            user: LongByReference,
        ): Boolean
    }

    private companion object {
        val kernel: Kernel = Native.load("kernel32", Kernel::class.java)
    }
}
