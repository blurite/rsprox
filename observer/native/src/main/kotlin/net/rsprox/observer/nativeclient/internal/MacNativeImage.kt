package net.rsprox.observer.nativeclient.internal

import com.github.icedland.iced.x86.Instruction
import com.github.icedland.iced.x86.dec.Decoder
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path

internal enum class MacNativeArchitecture(
    val cpu: Int,
) {
    X64(0x01000007),
    ARM64(0x0100000c),
}

/** File addresses are preferred virtual addresses until a capture applies the live image slide. */
internal class MacNativeImage(
    path: Path,
    requestedArchitecture: MacNativeArchitecture?,
) {
    constructor(path: Path) : this(path, null)

    data class Section(
        val address: Long,
        val size: Int,
        val offset: Int,
    )

    val bytes: ByteArray
    val buffer: ByteBuffer
    val base: Long
    val text: Section
    val constants: List<Section>
    val starts: LongArray
    val architecture: MacNativeArchitecture

    init {
        require(Files.size(path) in 32..MAX_IMAGE_BYTES) { "Invalid native client image size." }
        val file = Files.readAllBytes(path)
        val outer = ByteBuffer.wrap(file).order(ByteOrder.BIG_ENDIAN)
        bytes =
            if (outer.getInt(0) == FAT_MAGIC) {
                val count = outer.getInt(4)
                require(count in 1..16 && 8 + count * 20 <= file.size)
                val entries = (0 until count).map { 8 + it * 20 }
                val cpu =
                    requestedArchitecture?.cpu
                        ?: if (entries.any { outer.getInt(it) == CPU_X64 }) CPU_X64 else CPU_ARM64
                val entry = entries.single { outer.getInt(it) == cpu }
                val offset = outer.getInt(entry + 8)
                val size = outer.getInt(entry + 12)
                require(offset >= 0 && size >= 32 && offset <= file.size - size)
                file.copyOfRange(offset, offset + size)
            } else {
                file
            }
        buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        require(buffer.getInt(0) == MACH_MAGIC)
        architecture = MacNativeArchitecture.entries.singleOrNull { it.cpu == buffer.getInt(4) }
            ?: error("Unsupported native macOS executable architecture.")
        require(
            requestedArchitecture == null || requestedArchitecture == architecture,
        ) { "Client architecture changed." }
        require(buffer.getInt(12) == MH_EXECUTE)
        val count = buffer.getInt(16)
        val commandBytes = buffer.getInt(20)
        require(count in 1..4096 && commandBytes in 8..bytes.size - 32)
        var cursor = 32
        var preferredBase: Long? = null
        var code: Section? = null
        var functionData: Section? = null
        val tables = ArrayList<Section>()
        repeat(count) {
            require(cursor <= 32 + commandBytes - 8)
            val kind = buffer.getInt(cursor)
            val size = buffer.getInt(cursor + 4)
            require(size >= 8 && cursor <= 32 + commandBytes - size)
            if (kind == LC_SEGMENT_64) {
                require(size >= 72)
                val name = name(cursor + 8)
                if (name == "__TEXT") preferredBase = buffer.getLong(cursor + 24)
                val sections = buffer.getInt(cursor + 64)
                require(sections >= 0 && sections <= (size - 72) / 80)
                repeat(sections) { index ->
                    val entry = cursor + 72 + 80 * index
                    val sectionName = name(entry)
                    if (sectionName == "__text" || sectionName == "__const") {
                        val length = buffer.getLong(entry + 40)
                        val offset = buffer.getInt(entry + 48)
                        require(length in 1..bytes.size.toLong() && offset >= 0 && offset <= bytes.size - length)
                        val section = Section(buffer.getLong(entry + 32), length.toInt(), offset)
                        if (sectionName == "__text") code = section
                        if (sectionName == "__const" && name in setOf("__DATA", "__DATA_CONST")) tables += section
                    }
                }
            }
            if (kind == LC_FUNCTION_STARTS) {
                require(size >= 16)
                val offset = buffer.getInt(cursor + 8)
                val length = buffer.getInt(cursor + 12)
                require(offset >= 0 && length > 0 && offset <= bytes.size - length)
                functionData = Section(0, length, offset)
            }
            cursor += size
        }
        base = requireNotNull(preferredBase)
        text = requireNotNull(code)
        constants = tables
        val encoded = requireNotNull(functionData) { "Native function boundaries are unavailable." }
        val functions = ArrayList<Long>()
        var address = base
        var delta = 0L
        var shift = 0
        for (index in encoded.offset until encoded.offset + encoded.size) {
            val word = bytes[index].toInt() and 255
            require(shift < 63)
            delta = delta or ((word and 127).toLong() shl shift)
            if (word and 128 != 0) {
                shift += 7
            } else {
                if (delta == 0L) break
                require(delta > 0 && address <= Long.MAX_VALUE - delta)
                address += delta
                if (address in text.address until text.address + text.size) functions += address
                delta = 0
                shift = 0
            }
        }
        require(functions.isNotEmpty() && shift == 0)
        functions += text.address + text.size
        starts = functions.toLongArray()
    }

    private fun name(offset: Int): String = String(bytes, offset, 16, Charsets.US_ASCII).trimEnd('\u0000')

    fun function(address: Long): List<Instruction> {
        require(
            architecture == MacNativeArchitecture.X64,
        ) { "This native capture analyzer requires Intel machine code." }
        val found = starts.binarySearch(address)
        val index = if (found >= 0) found else -found - 2
        require(index in 0 until starts.lastIndex)
        val start = starts[index]
        val end = starts[index + 1]
        require(end - start <= MAX_FUNCTION_BYTES) { "Native function is too large to analyze." }
        val offset = text.offset + (start - text.address).toInt()
        val decoder = Decoder(64, bytes.copyOfRange(offset, offset + (end - start).toInt()), start)
        val result = ArrayList<Instruction>()
        while (decoder.ip < end) {
            val instruction = decoder.decode()
            if (instruction.isInvalid) break
            result += instruction
        }
        return result
    }

    fun functionStart(address: Long): Long {
        val found = starts.binarySearch(address)
        val index = if (found >= 0) found else -found - 2
        require(index in 0 until starts.lastIndex)
        return starts[index]
    }

    fun armFunction(address: Long): List<MacArmInstruction> {
        require(architecture == MacNativeArchitecture.ARM64)
        val start = functionStart(address)
        val end = starts[starts.binarySearch(start) + 1]
        require((end - start) % 4 == 0L && end - start <= MAX_FUNCTION_BYTES)
        val offset = text.offset + (start - text.address).toInt()
        return List(((end - start) / 4).toInt()) { index ->
            MacArmInstruction(
                start + index * 4,
                buffer.getInt(
                    offset + index * 4,
                ),
            )
        }
    }

    fun vtables(method: Long): Set<Long> =
        constants
            .flatMap { section ->
                (section.offset until section.offset + section.size - Long.SIZE_BYTES step Long.SIZE_BYTES)
                    .filter { buffer.getLong(it) == method }
                    .mapNotNull { slot ->
                        var first = slot
                        while (first >= section.offset + 16 &&
                            (buffer.getLong(first - 16) != 0L || buffer.getLong(first - 8) != 0L)
                        ) {
                            first -= Long.SIZE_BYTES
                        }
                        if (first < section.offset + 16) null else section.address + first - section.offset
                    }
            }.toSet()

    private companion object {
        const val FAT_MAGIC = 0xcafebabe.toInt()
        const val MACH_MAGIC = 0xfeedfacf.toInt()
        const val CPU_X64 = 0x01000007
        const val CPU_ARM64 = 0x0100000c
        const val MH_EXECUTE = 2
        const val LC_SEGMENT_64 = 0x19
        const val LC_FUNCTION_STARTS = 0x26
        const val MAX_IMAGE_BYTES = 256L * 1024 * 1024
        const val MAX_FUNCTION_BYTES = 4 * 1024 * 1024
    }
}
