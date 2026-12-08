package net.rsprox.observer.nativeclient.internal

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path

/** Bounded PE reads shared by native cipher and window-startup recognition. */
internal class WindowsNativeImage(
    path: Path,
) {
    data class Function(
        val start: Int,
        val end: Int,
    )

    private data class Section(
        val rva: Int,
        val virtualSize: Int,
        val rawOffset: Int,
        val rawSize: Int,
        val flags: Int,
    )

    val bytes: ByteArray
    val base: Long
    val imageSize: Int
    val timestamp: Int
    val functions: List<Function>
    private val buffer: ByteBuffer
    private val optional: Int
    private val sections: List<Section>

    init {
        require(Files.size(path) in DOS_HEADER_BYTES..MAX_EXECUTABLE_BYTES.toLong())
        bytes = Files.newInputStream(path).use { it.readNBytes(MAX_EXECUTABLE_BYTES + 1) }
        require(bytes.size <= MAX_EXECUTABLE_BYTES)
        buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        require(short(0) == 0x5a4d) { "Missing DOS header." }
        val pe = integer(0x3c)
        range(pe, COFF_HEADER_BYTES)
        require(integer(pe) == 0x4550 && short(pe + 4) == 0x8664) { "Requires Windows x64 PE." }
        timestamp = integer(pe + 8)
        optional = pe + COFF_HEADER_BYTES
        range(optional, short(pe + 20))
        require(short(pe + 20) >= 160 && short(optional) == 0x20b)
        base = buffer.getLong(optional + 24)
        imageSize = integer(optional + 56)
        require(imageSize in 1..MAX_IMAGE_BYTES)
        val count = short(pe + 6)
        require(count in 1..MAX_SECTIONS)
        val table = optional + short(pe + 20)
        range(table, count * SECTION_HEADER_BYTES)
        sections =
            List(count) { index ->
                val entry = table + index * SECTION_HEADER_BYTES
                Section(
                    rva = integer(entry + 12),
                    virtualSize = integer(entry + 8),
                    rawOffset = integer(entry + 20),
                    rawSize = integer(entry + 16),
                    flags = integer(entry + 36),
                ).also {
                    range(it.rawOffset, it.rawSize)
                    require(it.rva >= 0 && it.virtualSize >= 0)
                    require(it.rva.toLong() + maxOf(it.virtualSize, it.rawSize) <= imageSize)
                }
            }
        val functionRva = integer(optional + 112 + 3 * 8)
        val functionBytes = integer(optional + 112 + 3 * 8 + 4)
        require(functionBytes in EXCEPTION_ENTRY_BYTES..MAX_EXCEPTION_TABLE_BYTES)
        require(functionBytes % EXCEPTION_ENTRY_BYTES == 0)
        val functionTable = offset(functionRva, functionBytes)
        functions =
            List(functionBytes / EXCEPTION_ENTRY_BYTES) { index ->
                val entry = functionTable + index * EXCEPTION_ENTRY_BYTES
                Function(integer(entry), integer(entry + 4))
            }.filter { it.end > it.start && executable(it.start, it.end - it.start) }
    }

    val imports: Map<Long, String> by lazy {
        val importRva = integer(optional + 112 + 8)
        val importBytes = integer(optional + 112 + 12)
        require(importBytes in IMPORT_ENTRY_BYTES..MAX_IMPORT_BYTES)
        val table = offset(importRva, importBytes)
        val result = HashMap<Long, String>()
        var ended = false
        for (entry in table..table + importBytes - IMPORT_ENTRY_BYTES step IMPORT_ENTRY_BYTES) {
            if (integer(entry + 12) == 0) {
                ended = true
                break
            }
            val library = string(integer(entry + 12)).lowercase()
            val names = integer(entry).takeIf { it != 0 } ?: integer(entry + 16)
            val addresses = integer(entry + 16)
            var terminated = false
            for (index in 0 until MAX_IMPORTS_PER_LIBRARY) {
                val name = buffer.getLong(offset(names + index * Long.SIZE_BYTES, Long.SIZE_BYTES))
                if (name == 0L) {
                    terminated = true
                    break
                }
                if (name < 0L) continue // Ordinal imports have no stable API name.
                require(name <= Int.MAX_VALUE - 2)
                val symbol = string(name.toInt() + 2)
                offset(addresses + index * Long.SIZE_BYTES, Long.SIZE_BYTES)
                if (library in setOf("user32.dll", "kernel32.dll", "kernelbase.dll")) {
                    result[base + addresses + index * Long.SIZE_BYTES] = symbol
                }
            }
            require(terminated) { "Unterminated native import table." }
        }
        require(ended) { "Unterminated native import directory." }
        result
    }

    fun code(function: Function): ByteArray {
        val length = function.end - function.start
        val start = offset(function.start, length)
        return bytes.copyOfRange(start, start + length)
    }

    fun executable(
        rva: Int,
        length: Int = 1,
    ): Boolean = sections.any { it.flags and EXECUTABLE_SECTION != 0 && contains(it, rva, length, it.rawSize) }

    fun zeroInitializedPointer(rva: Int): Boolean =
        rva % Long.SIZE_BYTES == 0 &&
            sections.any { section ->
                section.flags and WRITABLE_SECTION != 0 &&
                    contains(section, rva, Long.SIZE_BYTES, maxOf(section.virtualSize, section.rawSize)) &&
                    (0 until Long.SIZE_BYTES).all { index ->
                        val displacement = rva - section.rva + index
                        displacement >= section.rawSize || bytes[section.rawOffset + displacement] == 0.toByte()
                    }
            }

    private fun contains(
        section: Section,
        rva: Int,
        length: Int,
        size: Int,
    ): Boolean = rva >= section.rva && length > 0 && rva.toLong() + length <= section.rva.toLong() + size

    private fun offset(
        rva: Int,
        length: Int,
    ): Int {
        val section = sections.single { contains(it, rva, length, it.rawSize) }
        return section.rawOffset + rva - section.rva
    }

    private fun string(rva: Int): String {
        val value = StringBuilder()
        for (index in 0 until MAX_IMPORT_NAME_BYTES) {
            val character = bytes[offset(rva + index, 1)].toInt() and 255
            if (character == 0) return value.toString()
            require(character in 32..126)
            value.append(character.toChar())
        }
        error("Native import name exceeds its size limit.")
    }

    private fun short(offset: Int): Int = buffer.getShort(offset).toInt() and 65535

    private fun integer(offset: Int): Int = buffer.getInt(offset)

    private fun range(
        offset: Int,
        length: Int,
    ) {
        require(
            offset >= 0 && length >= 0 && offset.toLong() + length <= bytes.size,
        ) { "Invalid native executable range." }
    }

    private companion object {
        const val DOS_HEADER_BYTES = 64L
        const val MAX_EXECUTABLE_BYTES = 256 * 1024 * 1024
        const val MAX_IMAGE_BYTES = 1024 * 1024 * 1024
        const val COFF_HEADER_BYTES = 24
        const val SECTION_HEADER_BYTES = 40
        const val MAX_SECTIONS = 96
        const val EXCEPTION_ENTRY_BYTES = 12
        const val MAX_EXCEPTION_TABLE_BYTES = 12_000_000
        const val IMPORT_ENTRY_BYTES = 20
        const val MAX_IMPORT_BYTES = 1024 * 1024
        const val MAX_IMPORTS_PER_LIBRARY = 65536
        const val MAX_IMPORT_NAME_BYTES = 512
        const val EXECUTABLE_SECTION = 0x20000000
        const val WRITABLE_SECTION = -0x80000000
    }
}
