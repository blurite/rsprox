@file:Suppress("JAVA_MODULE_DOES_NOT_EXPORT_PACKAGE")

package net.rsprox.observer.reader

import sun.jvm.hotspot.debugger.Address
import sun.jvm.hotspot.debugger.DebuggerBase
import sun.jvm.hotspot.debugger.DebuggerException
import sun.jvm.hotspot.debugger.DebuggerUtilities
import sun.jvm.hotspot.debugger.JVMDebugger
import sun.jvm.hotspot.debugger.MachineDescription
import sun.jvm.hotspot.debugger.MachineDescriptionAArch64
import sun.jvm.hotspot.debugger.MachineDescriptionAMD64
import sun.jvm.hotspot.debugger.OopHandle
import sun.jvm.hotspot.debugger.ProcessInfo
import sun.jvm.hotspot.debugger.ThreadProxy
import sun.jvm.hotspot.debugger.UnalignedAddressException
import sun.jvm.hotspot.debugger.cdbg.CDebugger
import java.lang.Long as JavaLong

/** Memory-only SA adapter. Native debugging and thread control belong to the parent. */
internal abstract class ReadOnlyDebugger :
    DebuggerBase(),
    JVMDebugger {
    init {
        machDesc = if (getCPU() == "aarch64") MachineDescriptionAArch64() else MachineDescriptionAMD64()
        utils =
            if (Runtime.version().feature() == 21) {
                // The Java 21 SA adds an alignment-policy argument to this constructor.
                DebuggerUtilities::class.java
                    .getConstructor(JavaLong.TYPE, Boolean::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)
                    .newInstance(machDesc.addressSize, machDesc.isBigEndian, false)
            } else {
                LegacyDebuggerUtilities(machDesc)
            }
        initCache(4096, 4096)
    }

    private class LegacyDebuggerUtilities(
        description: MachineDescription,
    ) : DebuggerUtilities(description.addressSize, description.isBigEndian) {
        override fun checkAlignment(
            address: Long,
            alignment: Long,
        ) {
            // HotSpot's Windows layouts can store an eight-byte value on a four-byte boundary.
            if (address % alignment != 0L && (alignment != 8L || address % 4 != 0L)) {
                throw UnalignedAddressException(address)
            }
        }
    }

    override fun getMachineDescription(): MachineDescription = machDesc

    override fun getOS(): String = "win32"

    override fun getCPU(): String =
        if (System.getProperty("os.arch") in
            setOf("aarch64", "arm64")
        ) {
            "aarch64"
        } else {
            "amd64"
        }

    override fun hasProcessList(): Boolean = false

    override fun getProcessList(): List<ProcessInfo> = unsupported()

    override fun attach(processID: Int): Unit = unsupported()

    override fun attach(
        executableName: String?,
        coreFileName: String?,
    ): Unit = unsupported()

    override fun hasConsole(): Boolean = false

    override fun consoleExecuteCommand(command: String?): String = unsupported()

    override fun getConsolePrompt(): String = unsupported()

    override fun getCDebugger(): CDebugger? = null

    override fun getThreadForIdentifierAddress(address: Address?): ThreadProxy = unsupported()

    override fun getThreadForThreadId(id: Long): ThreadProxy = unsupported()

    override fun parseAddress(value: String): Address? =
        newAddress(JavaLong.parseUnsignedLong(value.removePrefix("0x"), 16))

    override fun getAddressValue(address: Address?): Long = address?.asLongValue() ?: 0L

    override fun lookupOop(
        objectName: String?,
        symbol: String,
    ): OopHandle? = lookup(objectName, symbol)?.asLongValue()?.let(::newOop)

    fun newAddress(value: Long): Address? = if (value == 0L) null else MemoryAddress(value)

    private fun newOop(value: Long): OopHandle? = if (value == 0L) null else MemoryOopHandle(value)

    private fun unsupported(): Nothing = throw DebuggerException("This reader supports memory inspection only.")

    private fun readOnly(): Nothing = throw UnsupportedOperationException("The observer memory backend is read-only.")

    private open inner class MemoryAddress(
        private val value: Long,
    ) : Address {
        override fun asLongValue(): Long = value

        override fun equals(other: Any?): Boolean = other is MemoryAddress && value == other.value

        override fun hashCode(): Int = value.hashCode()

        override fun toString(): String = "0x" + JavaLong.toUnsignedString(value, 16)

        override fun getCIntegerAt(
            offset: Long,
            numBytes: Long,
            isUnsigned: Boolean,
        ): Long =
            readCInteger(
                value + offset,
                numBytes,
                isUnsigned,
            )

        override fun getAddressAt(offset: Long): Address? = newAddress(readAddressValue(value + offset))

        override fun getCompOopAddressAt(offset: Long): Address? = newAddress(readCompOopAddressValue(value + offset))

        override fun getCompKlassAddressAt(offset: Long): Address? =
            newAddress(readCompKlassAddressValue(value + offset))

        override fun getJBooleanAt(offset: Long): Boolean = readJBoolean(value + offset)

        override fun getJByteAt(offset: Long): Byte = readJByte(value + offset)

        override fun getJCharAt(offset: Long): Char = readJChar(value + offset)

        override fun getJDoubleAt(offset: Long): Double = readJDouble(value + offset)

        override fun getJFloatAt(offset: Long): Float = readJFloat(value + offset)

        override fun getJIntAt(offset: Long): Int = readJInt(value + offset)

        override fun getJLongAt(offset: Long): Long = readJLong(value + offset)

        override fun getJShortAt(offset: Long): Short = readJShort(value + offset)

        override fun getOopHandleAt(offset: Long): OopHandle? = newOop(readAddressValue(value + offset))

        override fun getCompOopHandleAt(offset: Long): OopHandle? = newOop(readCompOopAddressValue(value + offset))

        override fun setCIntegerAt(
            offset: Long,
            numBytes: Long,
            value: Long,
        ): Unit = readOnly()

        override fun setAddressAt(
            offset: Long,
            value: Address?,
        ): Unit = readOnly()

        override fun setJBooleanAt(
            offset: Long,
            value: Boolean,
        ): Unit = readOnly()

        override fun setJByteAt(
            offset: Long,
            value: Byte,
        ): Unit = readOnly()

        override fun setJCharAt(
            offset: Long,
            value: Char,
        ): Unit = readOnly()

        override fun setJDoubleAt(
            offset: Long,
            value: Double,
        ): Unit = readOnly()

        override fun setJFloatAt(
            offset: Long,
            value: Float,
        ): Unit = readOnly()

        override fun setJIntAt(
            offset: Long,
            value: Int,
        ): Unit = readOnly()

        override fun setJLongAt(
            offset: Long,
            value: Long,
        ): Unit = readOnly()

        override fun setJShortAt(
            offset: Long,
            value: Short,
        ): Unit = readOnly()

        override fun setOopHandleAt(
            offset: Long,
            value: OopHandle?,
        ): Unit = readOnly()

        override fun addOffsetTo(offset: Long): Address? = newAddress(value + offset)

        override fun addOffsetToAsOopHandle(offset: Long): OopHandle? = newOop(value + offset)

        override fun minus(other: Address?): Long = value - getAddressValue(other)

        override fun lessThan(other: Address?): Boolean = compare(other) < 0

        override fun lessThanOrEqual(other: Address?): Boolean = compare(other) <= 0

        override fun greaterThan(other: Address?): Boolean = compare(other) > 0

        override fun greaterThanOrEqual(other: Address?): Boolean = compare(other) >= 0

        override fun andWithMask(mask: Long): Address? = newAddress(value and mask)

        override fun orWithMask(mask: Long): Address? = newAddress(value or mask)

        override fun xorWithMask(mask: Long): Address? = newAddress(value xor mask)

        private fun compare(other: Address?): Int = JavaLong.compareUnsigned(value, getAddressValue(other))
    }

    private inner class MemoryOopHandle(
        value: Long,
    ) : MemoryAddress(value),
        OopHandle
}
