package net.rsprox.patch.native

import java.nio.ByteBuffer
import java.nio.ByteOrder

internal object NativeCustomizations {
    fun varpEdits(
        source: ByteArray,
        executable: NativeExecutable,
        count: NativeVarpCount,
    ): List<NativeEdit> {
        val code = executable.code
        val bytes = littleEndianInt(count.original)
        val replacement = littleEndianInt(count.replacement)
        val image = ByteBuffer.wrap(source).order(ByteOrder.LITTLE_ENDIAN)
        return (code.start + 9..code.end - 12).mapNotNull { opcode ->
            if (source[opcode] != 0xBA.toByte() || source[opcode + 5] != 0xE8.toByte()) return@mapNotNull null
            if (!bytes.indices.all { source[opcode + 1 + it] == bytes[it] }) return@mapNotNull null
            val displacement = image.getInt(opcode + 6)
            val target = opcode + 10L + displacement
            val contextMatches =
                when (executable.platform) {
                    NativePlatform.WINDOWS ->
                        target in code.start.toLong() until code.end.toLong() &&
                            (
                                source.matchesAt(opcode - 9, windowsVarpStatics) ||
                                    source.matchesAt(opcode - windowsVarpLookup.size, windowsVarpLookup) ||
                                    source.matchesAt(opcode - 3, windowsVarpSetup)
                            )
                    NativePlatform.MACOS ->
                        source.matchesAt(opcode - 5, macVarpSetup) &&
                            source.matchesAt(opcode + 10, testReturn) &&
                            isMacAllocationStub(source, executable, target)
                }
            if (!contextMatches) return@mapNotNull null
            NativeEdit("varp count", code, opcode + 1, replacement)
        }
    }

    private fun isMacAllocationStub(
        source: ByteArray,
        executable: NativeExecutable,
        target: Long,
    ): Boolean {
        val stubs = executable.stubs ?: return false
        val virtualTarget = executable.code.virtualAddress + (target - executable.code.start)
        val relative = virtualTarget - stubs.virtualAddress
        // The aligned-allocation call resolves through a six-byte indirect jump in __stubs.
        return relative in 0L..(stubs.end - stubs.start - 6L) &&
            relative % 6 == 0L &&
            source.matchesAt(stubs.start + relative.toInt(), macIndirectJump)
    }

    private val windowsVarpStatics = nativeBytePattern("33 C0 48 8D 0D ?? ?? ?? ??")
    private val windowsVarpLookup = nativeBytePattern("48 8D 0C 9B 48 8D 0C CA")
    private val windowsVarpSetup = nativeBytePattern("45 33 C0")
    private val macVarpSetup = nativeBytePattern("BE 10 00 00 00")
    private val testReturn = nativeBytePattern("85 C0")
    private val macIndirectJump = nativeBytePattern("FF 25")
}
