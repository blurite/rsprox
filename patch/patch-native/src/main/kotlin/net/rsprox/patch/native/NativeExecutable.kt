package net.rsprox.patch.native

import java.nio.ByteBuffer
import java.nio.ByteOrder

public class NativeExecutable private constructor(
    public val platform: NativePlatform,
    public val code: Section,
    public val strings: Section,
    public val constants: Section? = null,
    public val stubs: Section? = null,
) {
    init {
        val sections = listOfNotNull(code, strings, constants, stubs).sortedBy { it.start }
        check(sections.zipWithNext().all { (first, second) -> first.end <= second.start }) {
            "Overlapping native executable sections"
        }
    }

    public class Section internal constructor(
        public val name: String,
        public val start: Int,
        public val end: Int,
        public val virtualAddress: Long = 0L,
    )

    public companion object {
        public fun read(bytes: ByteArray): NativeExecutable {
            val image = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            check(bytes.size >= 4) { "Truncated native executable" }
            return when {
                image.getShort(0) == 0x5A4D.toShort() -> readPe(image)
                image.getInt(0) == 0xFEEDFACF.toInt() -> readMachO(image)
                else -> error("Expected an x64 PE or thin x86-64 Mach-O native executable")
            }
        }

        private fun readPe(image: ByteBuffer): NativeExecutable {
            val size = image.limit()
            check(size >= 64) { INVALID_PE }
            val pe = image.getInt(0x3C)
            check(pe in 64..(size - 24)) { INVALID_PE }
            check(image.getInt(pe) == 0x4550 && image.getShort(pe + 4) == 0x8664.toShort()) { INVALID_PE }
            val count = image.getShort(pe + 6).toInt() and 0xFFFF
            val optionalSize = image.getShort(pe + 20).toInt() and 0xFFFF
            val optionalHeader = pe + 24
            check(optionalSize in 2..(size - optionalHeader) && image.getShort(optionalHeader) == 0x20B.toShort()) {
                INVALID_PE
            }
            val table = optionalHeader + optionalSize
            check(count in 1..((size - table) / 40)) { INVALID_PE }
            val headersEnd = table + count * 40
            val sections = mutableListOf<Section>()
            for (record in table until headersEnd step 40) {
                val name = image.nameAt(record, 8)
                if (name != ".text" && name != ".rdata") continue
                val flags = image.getInt(record + 36)
                val executable = flags and 0x20000020 == 0x20000020
                check(if (name == ".text") executable else flags and 0x20000000 == 0) { INVALID_PE }
                val virtualSize = image.getInt(record + 8)
                val fileSize = image.getInt(record + 16)
                val offset = image.getInt(record + 20)
                check(virtualSize > 0 && fileSize > 0 && offset in headersEnd..(size - fileSize)) { INVALID_PE }
                sections += Section(name, offset, offset + minOf(virtualSize, fileSize))
            }
            return NativeExecutable(
                NativePlatform.WINDOWS,
                sections.requireSection(".text"),
                sections.requireSection(".rdata"),
            )
        }

        private fun readMachO(image: ByteBuffer): NativeExecutable {
            val size = image.limit()
            check(size >= 32 && image.getInt(4) == 0x01000007 && image.getInt(12) == 2) { INVALID_MACHO }
            val count = image.getInt(16)
            val commandBytes = image.getInt(20)
            check(commandBytes in 8..(size - 32) && count in 1..(commandBytes / 8)) { INVALID_MACHO }
            val commandsEnd = 32 + commandBytes
            val sections = mutableListOf<Section>()
            var command = 32
            repeat(count) {
                check(command <= commandsEnd - 8) { INVALID_MACHO }
                val commandSize = image.getInt(command + 4)
                check(commandSize in 8..(commandsEnd - command)) { INVALID_MACHO }
                if (image.getInt(command) == 0x19) {
                    readMachOSegment(image, command, commandSize, sections)
                }
                command += commandSize
            }
            check(command == commandsEnd) { INVALID_MACHO }
            return NativeExecutable(
                NativePlatform.MACOS,
                sections.requireSection("__text"),
                sections.requireSection("__cstring"),
                sections.requireSection("__const"),
                sections.singleOrNull { it.name == "__stubs" },
            )
        }

        private fun readMachOSegment(
            image: ByteBuffer,
            command: Int,
            commandSize: Int,
            sections: MutableList<Section>,
        ) {
            check(commandSize >= 72) { INVALID_MACHO }
            if (image.nameAt(command + 8, 16) != "__TEXT") return
            val fileStart = image.getLong(command + 40)
            val fileSize = image.getLong(command + 48)
            check(fileStart >= 0 && fileSize in 0..(image.limit() - fileStart)) { INVALID_MACHO }
            val fileEnd = fileStart + fileSize
            val count = image.getInt(command + 64)
            check(count in 0..((commandSize - 72) / 80)) { INVALID_MACHO }
            repeat(count) { index ->
                val record = command + 72 + 80 * index
                val name = image.nameAt(record, 16)
                if (name !in machOSections) return@repeat
                check(image.nameAt(record + 16, 16) == "__TEXT") { INVALID_MACHO }
                val length = image.getLong(record + 40)
                val offset = image.getInt(record + 48)
                check(offset.toLong() >= fileStart && length in 1..(fileEnd - offset)) { INVALID_MACHO }
                sections += Section(name, offset, offset + length.toInt(), image.getLong(record + 32))
            }
        }

        private fun List<Section>.requireSection(name: String): Section =
            checkNotNull(singleOrNull { it.name == name }) { "Expected one native executable section named $name" }

        private fun ByteBuffer.nameAt(
            offset: Int,
            length: Int,
        ): String =
            (offset until offset + length)
                .takeWhile {
                    get(it) != 0.toByte()
                }.joinToString("") { get(it).toInt().toChar().toString() }

        private const val INVALID_PE = "Invalid x64 PE header or section bounds"
        private const val INVALID_MACHO = "Invalid x86-64 Mach-O header or section bounds"
        private val machOSections = setOf("__text", "__cstring", "__const", "__stubs")
    }
}
