package net.rsprox.observer.linux

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path

/** Reads defined ELF64 symbols without loading code from the inspected image. */
public object ElfImage {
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
    private const val MAX_IMAGE_BYTES = 256L * 1024 * 1024
    private const val ELF_SIGNATURE = 0x464c457f
    private const val ELF_SHARED_OBJECT = 3
    private const val ELF_X86_64 = 62
    private const val ELF_SECTION_BYTES = 64
    private const val ELF_SYMBOL_BYTES = 24
    private const val ELF_SYMBOL_TABLE = 2
    private const val ELF_DYNAMIC_SYMBOL_TABLE = 11
    private const val MAX_SYMBOL_BYTES = 2048
}
