package net.rsprox.observer.nativeclient.internal

import com.github.icedland.iced.x86.Mnemonic
import com.github.icedland.iced.x86.OpKind
import com.github.icedland.iced.x86.dec.Decoder
import net.rsprox.observer.analyzeClientLayout
import java.nio.file.Path

private const val GOLDEN_RATIO_WORD = 0x9e3779b9L
private const val MAX_FUNCTION_BYTES = 64 * 1024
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

internal fun locateNativeClient(path: Path): NativeClientPlan = analyzeClientLayout { analyzeNativeClient(path) }

private fun analyzeNativeClient(path: Path): NativeClientPlan {
    val image = WindowsNativeImage(path)
    val base = image.base
    val matches = mutableListOf<NativeClientPlan>()
    for (function in image.functions) {
        val (start, end) = function
        if (end - start !in 1..MAX_FUNCTION_BYTES) continue
        val code = image.code(function)
        var window = 0L
        val hasGoldenRatio =
            code.indices.any { position ->
                window = (window ushr 8) or ((code[position].toLong() and 255) shl 24)
                position >= 3 && window == GOLDEN_RATIO_WORD
            }
        if (!hasGoldenRatio) continue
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
