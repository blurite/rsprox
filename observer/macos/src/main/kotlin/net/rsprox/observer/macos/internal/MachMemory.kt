package net.rsprox.observer.macos.internal

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.NativeLibrary
import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.LongByReference
import net.rsprox.observer.macos.MacPermissionException
import net.rsprox.observer.macos.MacProcesses
import net.rsprox.observer.macos.MacProtocol
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Owns a read port only. It never suspends, writes, patches, or terminates the target. */
internal class MachMemory(
    private val process: MacProcesses.Process,
) : AutoCloseable {
    @Suppress("ktlint:standard:function-naming")
    private interface Api : Library {
        fun task_read_for_pid(
            self: Int,
            pid: Int,
            port: IntByReference,
        ): Int

        fun mach_vm_read_overwrite(
            task: Int,
            address: Long,
            size: Long,
            buffer: Pointer,
            actual: LongByReference,
        ): Int

        fun mach_port_deallocate(
            self: Int,
            port: Int,
        ): Int

        fun task_info(
            task: Int,
            flavor: Int,
            buffer: Pointer,
            count: IntByReference,
        ): Int
    }

    private val api = Native.load("System", Api::class.java)
    private val self = NativeLibrary.getInstance("System").getGlobalVariableAddress("mach_task_self_").getInt(0)
    private var task = 0

    init {
        verify()
        val port = IntByReference()
        if (api.task_read_for_pid(self, process.pid, port) != 0 || port.value == 0) {
            throw MacPermissionException(
                false,
                "macOS is protecting the client's memory. Review the one-time Recovery setup to allow capture.",
            )
        }
        task = port.value
    }

    fun verify() {
        val actual = MacProcesses.inspect(process.pid)
        if (!process.sameInstance(actual)) throw IOException("Client process identity changed.")
    }

    fun read(
        address: Long,
        size: Int,
    ): ByteArray {
        require(address > 0 && size in 1..MacProtocol.MAX_READ && address <= Long.MAX_VALUE - size)
        verify()
        return Memory(size.toLong()).use { buffer ->
            val actual = LongByReference()
            if (task == 0 ||
                api.mach_vm_read_overwrite(task, address, size.toLong(), buffer, actual) != 0 ||
                actual.value != size.toLong()
            ) {
                throw IOException("Client memory is unavailable or has changed.")
            }
            buffer.getByteArray(0, size)
        }
    }

    fun jvm(): Pair<Long, String> = image("The client's JVM is still loading.") { it.endsWith("/libjvm.dylib") }

    fun executable(): Pair<Long, String> =
        image("The client's executable image is unavailable.") { it == process.executable.toString() }

    private fun image(
        unavailable: String,
        matches: (String) -> Boolean,
    ): Pair<Long, String> =
        Memory(DYLD_INFO_BYTES).use { info ->
            if (api.task_info(task, TASK_DYLD_INFO, info, IntByReference(DYLD_INFO_INTEGERS)) != 0) {
                throw IOException("Client module information is unavailable.")
            }
            val header = ByteBuffer.wrap(read(info.getLong(0), 16)).order(ByteOrder.LITTLE_ENDIAN)
            val count = header.getInt(4)
            val array = header.getLong(8)
            require(count in 1..16_384 && array > 0)
            val entries = ByteBuffer.wrap(read(array, count * DYLD_IMAGE_BYTES)).order(ByteOrder.LITTLE_ENDIAN)
            for (index in 0 until count) {
                val path = text(entries.getLong(index * DYLD_IMAGE_BYTES + 8))
                if (matches(path)) return entries.getLong(index * DYLD_IMAGE_BYTES) to path
            }
            throw IOException(unavailable)
        }

    private fun text(address: Long): String {
        val output = ByteArrayOutputStream()
        var offset = 0
        while (offset < MAX_PATH_BYTES) {
            val pointer = address + offset
            val value = read(pointer, minOf(64, 4096 - (pointer and 4095).toInt(), MAX_PATH_BYTES - offset))
            val end = value.indexOf(0)
            output.write(value, 0, if (end < 0) value.size else end)
            if (end >= 0) return output.toString(Charsets.UTF_8.name())
            offset += value.size
        }
        throw IOException("Client module path is too long.")
    }

    override fun close() {
        if (task != 0) api.mach_port_deallocate(self, task)
        task = 0
    }

    private companion object {
        const val TASK_DYLD_INFO = 17
        const val DYLD_INFO_BYTES = 24L
        const val DYLD_INFO_INTEGERS = 6
        const val DYLD_IMAGE_BYTES = 24
        const val MAX_PATH_BYTES = 4096
    }
}
