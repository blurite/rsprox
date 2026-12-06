@file:Suppress("JAVA_MODULE_DOES_NOT_EXPORT_PACKAGE")

package net.rsprox.observer.reader

import com.sun.jna.NativeLibrary
import com.sun.jna.Pointer
import net.rsprox.observer.linux.ElfImage
import net.rsprox.observer.linux.LinuxMemory
import net.rsprox.observer.linux.LinuxProcesses
import sun.jvm.hotspot.debugger.Address
import sun.jvm.hotspot.debugger.DebuggerException
import sun.jvm.hotspot.debugger.ReadResult
import java.io.IOException

internal class LinuxProcessMemory(
    private val pid: Int,
    expectedStartTicks: Long,
) : ProcessMemory() {
    private val local: LinuxProcesses.Module
    private val target: LinuxProcesses.Module
    private val jvm: NativeLibrary
    private val vtables: Map<String, Long>
    private var closed = false

    init {
        require(LinuxProcesses.startTicks(pid) == expectedStartTicks) { "Client process identity changed." }
        local = LinuxProcesses.module("self", "libjvm.so")
        target = LinuxProcesses.module(pid, "libjvm.so")
        require(LinuxProcesses.sha256(local.path).contentEquals(LinuxProcesses.sha256(target.path))) {
            "Reader and client JVM binaries do not match."
        }
        LinuxMemory.read(pid, target.base, 16)
        jvm = NativeLibrary.getInstance(local.path.toString())
        vtables = ElfImage.symbols(local.path) { it.startsWith("_ZTV") }
        require(vtables.isNotEmpty()) { "The client JVM has no usable ELF vtable symbols." }
    }

    override fun getOS(): String = "linux"

    @Synchronized
    override fun lookup(
        objectName: String?,
        symbol: String,
    ): Address? =
        try {
            if (symbol.startsWith("_ZTV")) {
                // The Linux GCC ABI reserves the first two vtable words for offset-to-top and RTTI.
                vtables[symbol]?.let { newAddress(target.base + it + VTABLE_ADDRESS_POINT_BYTES) }
            } else {
                newAddress(target.base + Pointer.nativeValue(jvm.getGlobalVariableAddress(symbol)) - local.base)
            }
        } catch (_: UnsatisfiedLinkError) {
            null
        }

    @Synchronized
    override fun readBytesFromProcess(
        address: Long,
        count: Long,
    ): ReadResult {
        check(!closed)
        if (count !in 1..MAX_READ_BYTES) throw DebuggerException("Invalid memory read length.")
        return try {
            ReadResult(LinuxMemory.read(pid, address, count.toInt()))
        } catch (_: IOException) {
            ReadResult(address)
        }
    }

    override fun writeBytesToProcess(
        address: Long,
        count: Long,
        bytes: ByteArray,
    ): Nothing = throw UnsupportedOperationException("The observer memory backend is read-only.")

    @Synchronized
    override fun detach(): Boolean {
        closed = true
        clearCache()
        return true
    }

    private companion object {
        const val VTABLE_ADDRESS_POINT_BYTES = 16L
        const val MAX_READ_BYTES = 16L * 1024 * 1024
    }
}
