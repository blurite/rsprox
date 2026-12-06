package net.rsprox.observer.macos

import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path

/** Relative symbols from the target's matching Mach-O slice, including HotSpot vtables. */
public class MachImage(
    path: Path,
) {
    private val symbols: Map<String, Long>

    init {
        require(Files.size(path) in 32..256L * 1024 * 1024) { "Invalid JVM image size." }
        val bytes = Files.readAllBytes(path)
        val outer = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        val fat = outer.getInt(0)
        val slice =
            if (fat == FAT_MAGIC || fat == FAT_MAGIC_64) {
                val count = outer.getInt(4)
                require(count in 1..16)
                val entrySize = if (fat == FAT_MAGIC) 20 else 32
                val expected = if (System.getProperty("os.arch") in setOf("aarch64", "arm64")) CPU_ARM64 else CPU_X64
                val entry = (0 until count).map { 8 + it * entrySize }.single { outer.getInt(it) == expected }
                val offset =
                    if (fat ==
                        FAT_MAGIC
                    ) {
                        Integer.toUnsignedLong(outer.getInt(entry + 8))
                    } else {
                        outer.getLong(entry + 8)
                    }
                val size =
                    if (fat ==
                        FAT_MAGIC
                    ) {
                        Integer.toUnsignedLong(outer.getInt(entry + 12))
                    } else {
                        outer.getLong(entry + 16)
                    }
                require(offset >= 0 && size >= 32 && offset <= bytes.size - size)
                ByteBuffer.wrap(bytes, offset.toInt(), size.toInt()).slice().order(ByteOrder.LITTLE_ENDIAN)
            } else {
                ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            }
        require(slice.getInt(0) == MACH_MAGIC_64) { "Unsupported JVM Mach-O image." }
        val count = slice.getInt(16)
        val commandBytes = slice.getInt(20)
        require(count in 1..4096 && commandBytes in 8..slice.limit() - 32)
        var command = 32
        var preferredBase: Long? = null
        var table: Int? = null
        repeat(count) {
            require(command <= 32 + commandBytes - 8)
            val type = slice.getInt(command)
            val size = slice.getInt(command + 4)
            require(size >= 8 && command <= 32 + commandBytes - size)
            if (type == LC_SEGMENT_64) {
                require(size >= 72)
                val name = ByteArray(16).also { slice.duplicate().position(command + 8).get(it) }
                if (String(name, Charsets.US_ASCII).trimEnd('\u0000') ==
                    "__TEXT"
                ) {
                    preferredBase = slice.getLong(command + 24)
                }
            }
            if (type == LC_SYMTAB) {
                require(size >= 24 && table == null)
                table = command
            }
            command += size
        }
        val base = preferredBase ?: throw IOException("JVM text segment is unavailable.")
        val at = table ?: throw IOException("JVM symbol table is unavailable.")
        val entries = slice.getInt(at + 8)
        val entriesCount = slice.getInt(at + 12)
        val strings = slice.getInt(at + 16)
        val stringBytes = slice.getInt(at + 20)
        require(entries >= 0 && entriesCount >= 0 && entries.toLong() + entriesCount * 16L <= slice.limit())
        require(strings >= 0 && stringBytes >= 0 && strings.toLong() + stringBytes <= slice.limit())
        val result = HashMap<String, Long>()
        repeat(entriesCount) { index ->
            val entry = entries + index * 16
            val name = slice.getInt(entry)
            val kind = slice.get(entry + 4).toInt() and 255
            if (name > 0 && kind and N_STAB == 0 && kind and N_TYPE == N_SECT) {
                require(name < stringBytes)
                var end = strings + name
                while (end < strings + stringBytes && slice.get(end) != 0.toByte()) end++
                require(end < strings + stringBytes && end - strings - name <= 16_384)
                val value = ByteArray(end - strings - name).also { slice.duplicate().position(strings + name).get(it) }
                result[String(value, Charsets.UTF_8)] = slice.getLong(entry + 8) - base
            }
        }
        require("_gHotSpotVMStructs" in result && "__ZTV5Klass" in result) { "JVM inspection symbols are missing." }
        symbols = result
    }

    public fun offset(symbol: String): Long? = symbols["_$symbol"] ?: symbols[symbol]

    private companion object {
        const val FAT_MAGIC = 0xcafebabe.toInt()
        const val FAT_MAGIC_64 = 0xcafebabf.toInt()
        const val MACH_MAGIC_64 = 0xfeedfacf.toInt()
        const val CPU_X64 = 0x01000007
        const val CPU_ARM64 = 0x0100000c
        const val LC_SEGMENT_64 = 0x19
        const val LC_SYMTAB = 2
        const val N_STAB = 0xe0
        const val N_TYPE = 0x0e
        const val N_SECT = 0x0e
    }
}
