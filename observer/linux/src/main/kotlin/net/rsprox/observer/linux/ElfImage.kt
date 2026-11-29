package net.rsprox.observer.linux

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path

/** Reads ELF64 symbols and unwind metadata without loading code from the inspected image. */
public object ElfImage {
    public data class Function(
        public val rva: Long,
        public val code: ByteArray,
    )

    /** Stripped clients retain the sorted function-start table used by their unwinder. */
    public fun functions(path: Path): List<Function> {
        require(Files.size(path) in ELF_HEADER_BYTES..MAX_IMAGE_BYTES) { "Invalid ELF image size." }
        val bytes = Files.readAllBytes(path)
        val data = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        require(data.getInt(0) == ELF_SIGNATURE && bytes[4] == 2.toByte() && bytes[5] == 1.toByte())
        require(
            data.getShort(16).toInt() in setOf(ELF_EXECUTABLE, ELF_SHARED_OBJECT) &&
                data.getShort(18).toInt() == ELF_X86_64,
        )
        val table = range(data.getLong(32), 0, bytes.size)
        val entry = data.getShort(54).toInt() and 65535
        val count = data.getShort(56).toInt() and 65535
        require(entry == ELF_PROGRAM_BYTES && count in 1..MAX_PROGRAM_HEADERS)
        range(table.toLong(), entry.toLong() * count, bytes.size)

        data class Segment(
            val type: Int,
            val flags: Int,
            val offset: Int,
            val address: Long,
            val size: Int,
        )
        val segments =
            List(count) { index ->
                val position = table + index * entry
                val size = data.getLong(position + 32)
                Segment(
                    data.getInt(position),
                    data.getInt(position + 4),
                    range(data.getLong(position + 8), size, bytes.size),
                    data.getLong(position + 16),
                    size.toInt(),
                )
            }
        val base = segments.filter { it.type == ELF_LOAD }.minOf { it.address }
        val unwind = segments.single { it.type == ELF_UNWIND_HEADER }
        require(unwind.size >= UNWIND_HEADER_BYTES)
        // Version 1, PC-relative signed 32-bit frame pointer, unsigned 32-bit count,
        // and table entries relative to the unwind-header base (DW_EH_PE_datarel|sdata4).
        require(data.getInt(unwind.offset) == UNWIND_TABLE_FORMAT) { "Unsupported ELF unwind table encoding." }
        val functions = data.getInt(unwind.offset + 8)
        require(functions in 1..MAX_FUNCTIONS && functions.toLong() * 8 + UNWIND_HEADER_BYTES <= unwind.size)
        val starts =
            LongArray(functions) { index ->
                unwind.address + data.getInt(unwind.offset + UNWIND_HEADER_BYTES + index * 8)
            }
        require(starts.asSequence().zipWithNext().all { (left, right) -> left < right })
        return starts.withIndex().mapNotNull { (index, start) ->
            val segment =
                segments.singleOrNull {
                    it.type == ELF_LOAD &&
                        it.flags and ELF_EXECUTE != 0 &&
                        start >= it.address &&
                        start < it.address + it.size
                } ?: return@mapNotNull null
            val end =
                minOf(
                    starts.getOrElse(index + 1) { segment.address + segment.size },
                    segment.address + segment.size,
                )
            if (end - start !in 1..MAX_FUNCTION_BYTES.toLong()) return@mapNotNull null
            val offset = segment.offset + (start - segment.address).toInt()
            Function(start - base, bytes.copyOfRange(offset, offset + (end - start).toInt()))
        }
    }

    public fun symbols(
        path: Path,
        accept: (String) -> Boolean,
    ): Map<String, Long> {
        require(Files.size(path) in ELF_HEADER_BYTES..MAX_IMAGE_BYTES) { "Invalid ELF image size." }
        val bytes = Files.readAllBytes(path)
        val data = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        require(data.getInt(0) == ELF_SIGNATURE && bytes[4] == 2.toByte() && bytes[5] == 1.toByte()) {
            "Observation requires little-endian ELF64 images."
        }
        require(data.getShort(16).toInt() == ELF_SHARED_OBJECT && data.getShort(18).toInt() == ELF_X86_64)
        val table = range(data.getLong(40), 0, bytes.size)
        val entry = data.getShort(58).toInt() and 65535
        val count = data.getShort(60).toInt() and 65535
        require(entry == ELF_SECTION_BYTES && count > 0)
        range(table.toLong(), entry.toLong() * count, bytes.size)
        val result = HashMap<String, Long>()
        repeat(count) { index ->
            val section = table + index * entry
            if (data.getInt(section + 4) !in setOf(ELF_SYMBOL_TABLE, ELF_DYNAMIC_SYMBOL_TABLE)) return@repeat
            val size = data.getLong(section + 32)
            val offset = range(data.getLong(section + 24), size, bytes.size)
            val strings = data.getInt(section + 40)
            val symbolBytes = data.getLong(section + 56)
            require(strings in 0 until count && symbolBytes == ELF_SYMBOL_BYTES.toLong() && size % symbolBytes == 0L)
            val stringSection = table + strings * entry
            val stringSize = data.getLong(stringSection + 32)
            val stringStart = range(data.getLong(stringSection + 24), stringSize, bytes.size)
            for (symbol in offset until offset + size.toInt() step ELF_SYMBOL_BYTES) {
                val name = data.getInt(symbol)
                if (name < 0 || name.toLong() >= stringSize || data.getShort(symbol + 6).toInt() == 0) continue
                val start = stringStart + name
                var end = start
                while (end.toLong() < stringStart + stringSize &&
                    bytes[end] != 0.toByte() &&
                    end - start <= MAX_SYMBOL_BYTES
                ) {
                    end++
                }
                require(end.toLong() < stringStart + stringSize && end - start <= MAX_SYMBOL_BYTES)
                val text = String(bytes, start, end - start, Charsets.US_ASCII)
                if (accept(text)) result[text] = data.getLong(symbol + 8)
            }
        }
        return result
    }

    private fun range(
        offset: Long,
        size: Long,
        total: Int,
    ): Int {
        require(offset >= 0 && size >= 0 && offset <= total && size <= total - offset) { "Invalid ELF section bounds." }
        return offset.toInt()
    }

    private const val ELF_HEADER_BYTES = 64L
    private const val ELF_PROGRAM_BYTES = 56
    private const val MAX_PROGRAM_HEADERS = 256
    private const val ELF_LOAD = 1
    private const val ELF_EXECUTE = 1
    private const val ELF_UNWIND_HEADER = 0x6474e550
    private const val UNWIND_HEADER_BYTES = 12
    private const val UNWIND_TABLE_FORMAT = 0x3b031b01
    private const val MAX_FUNCTIONS = 500_000
    private const val MAX_FUNCTION_BYTES = 64 * 1024
    private const val MAX_IMAGE_BYTES = 256L * 1024 * 1024
    private const val ELF_SIGNATURE = 0x464c457f
    private const val ELF_EXECUTABLE = 2
    private const val ELF_SHARED_OBJECT = 3
    private const val ELF_X86_64 = 62
    private const val ELF_SECTION_BYTES = 64
    private const val ELF_SYMBOL_BYTES = 24
    private const val ELF_SYMBOL_TABLE = 2
    private const val ELF_DYNAMIC_SYMBOL_TABLE = 11
    private const val MAX_SYMBOL_BYTES = 2048
}
