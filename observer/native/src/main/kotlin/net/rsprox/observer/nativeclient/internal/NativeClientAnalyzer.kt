package net.rsprox.observer.nativeclient.internal

import com.github.icedland.iced.x86.Mnemonic
import com.github.icedland.iced.x86.OpKind
import com.github.icedland.iced.x86.dec.Decoder
import net.rsprox.observer.analyzeClientLayout
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path

private const val GOLDEN_RATIO_WORD = 0x9e3779b9L
private const val MAX_EXECUTABLE_BYTES = 256 * 1024 * 1024
private const val EXECUTABLE_SECTION = 0x20000000
private const val MAX_FUNCTION_BYTES = 64 * 1024
private const val DOS_HEADER_BYTES = 64
private const val DOS_SIGNATURE = 0x5a4d
private const val PE_SIGNATURE = 0x4550
private const val X64_MACHINE = 0x8664
private const val PE32_PLUS = 0x20b
private const val COFF_HEADER_BYTES = 24
private const val SECTION_HEADER_BYTES = 40
private const val EXCEPTION_ENTRY_BYTES = 12
private const val MAX_SECTIONS = 96
private const val MAX_EXCEPTION_TABLE_BYTES = 12_000_000
private const val INITIALIZATION_PREFIX_BYTES = 64

// ISAAC's eight-way mixer has seven distinct shift operations; left shift by eight repeats.
private val initializationShifts =
    setOf(
        Mnemonic.SHL to 11L,
        Mnemonic.SHR to 2L,
        Mnemonic.SHL to 8L,
        Mnemonic.SHR to 16L,
        Mnemonic.SHL to 10L,
        Mnemonic.SHR to 4L,
        Mnemonic.SHR to 9L,
    )

private data class Section(
    val rva: Int,
    val rawOffset: Int,
    val rawSize: Int,
    val flags: Int,
)

internal fun locateNativeClient(path: Path): NativeClientPlan = analyzeClientLayout { analyzeNativeClient(path) }

private fun analyzeNativeClient(path: Path): NativeClientPlan {
    require(Files.size(path) in DOS_HEADER_BYTES..MAX_EXECUTABLE_BYTES.toLong())
    val bytes = Files.newInputStream(path).use { it.readNBytes(MAX_EXECUTABLE_BYTES + 1) }
    require(bytes.size <= MAX_EXECUTABLE_BYTES)
    val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)

    fun short(offset: Int): Int = buffer.getShort(offset).toInt() and 0xffff

    fun integer(offset: Int): Int = buffer.getInt(offset)
    require(short(0) == DOS_SIGNATURE) { "Missing DOS header" }

    fun validRange(
        offset: Int,
        length: Int,
    ) {
        require(
            offset >= 0 && length >= 0 && offset.toLong() + length <= bytes.size,
        ) { "Invalid native executable range." }
    }
    val pe = integer(0x3c)
    validRange(pe, COFF_HEADER_BYTES)
    require(integer(pe) == PE_SIGNATURE && short(pe + 4) == X64_MACHINE) { "Requires Windows x64 PE" }
    val optional = pe + COFF_HEADER_BYTES
    validRange(optional, short(pe + 20))
    require(short(pe + 20) >= 144 && short(optional) == PE32_PLUS)
    val base = buffer.getLong(optional + 24)
    val sectionTable = optional + short(pe + 20)
    require(short(pe + 6) in 1..MAX_SECTIONS)
    validRange(sectionTable, short(pe + 6) * SECTION_HEADER_BYTES)
    val sections =
        List(short(pe + 6)) { index ->
            val offset = sectionTable + index * SECTION_HEADER_BYTES
            Section(integer(offset + 12), integer(offset + 20), integer(offset + 16), integer(offset + 36))
        }

    sections.forEach { validRange(it.rawOffset, it.rawSize) }

    fun offset(rva: Int): Int {
        val section = sections.single { rva.toLong() in it.rva.toLong() until it.rva.toLong() + it.rawSize }
        return section.rawOffset + rva - section.rva
    }
    val exceptionDirectory = optional + 112 + 3 * 8
    val functionTable = offset(integer(exceptionDirectory))
    val functionTableSize = integer(exceptionDirectory + 4)
    require(
        functionTableSize in EXCEPTION_ENTRY_BYTES..MAX_EXCEPTION_TABLE_BYTES &&
            functionTableSize % EXCEPTION_ENTRY_BYTES == 0,
    )
    validRange(functionTable, functionTableSize)
    val matches = mutableListOf<NativeClientPlan>()
    repeat(functionTableSize / EXCEPTION_ENTRY_BYTES) { index ->
        val entry = functionTable + index * EXCEPTION_ENTRY_BYTES
        val start = integer(entry)
        val end = integer(entry + 4)
        if (end - start !in 1..MAX_FUNCTION_BYTES) return@repeat
        if (sections.none { it.flags and EXECUTABLE_SECTION != 0 && start >= it.rva && end <= it.rva + it.rawSize }) {
            return@repeat
        }
        val raw = offset(start)
        validRange(raw, end - start)
        val code = bytes.copyOfRange(raw, raw + end - start)
        var window = 0L
        val hasGoldenRatio =
            code.indices.any { position ->
                window = (window ushr 8) or ((code[position].toLong() and 255) shl 24)
                position >= 3 && window == GOLDEN_RATIO_WORD
            }
        if (!hasGoldenRatio) return@repeat
        val decoder = Decoder(64, code, base + start)
        val shifts = mutableSetOf<Pair<Int, Long>>()
        var lastCall: Long? = null
        while (decoder.ip < base + end) {
            val instruction = decoder.decode()
            if (instruction.mnemonic == Mnemonic.SHL || instruction.mnemonic == Mnemonic.SHR) {
                if (instruction.op1Kind == OpKind.IMMEDIATE8) {
                    shifts += instruction.mnemonic to instruction.getImmediate(1)
                }
            }
            if (instruction.mnemonic == Mnemonic.CALL && instruction.op0Kind == OpKind.NEAR_BRANCH64) {
                lastCall = instruction.nearBranchTarget - base
            }
        }
        if (shifts.containsAll(initializationShifts) && lastCall != null) {
            matches += NativeClientPlan(start, code.copyOfRange(0, minOf(INITIALIZATION_PREFIX_BYTES, code.size)))
        }
    }
    // Captured initialization is independently verified against canonical ISAAC on the consumer.
    require(matches.size == 1) { "Cannot uniquely identify native ISAAC initialization (${matches.size} candidates)." }
    return matches.single()
}
