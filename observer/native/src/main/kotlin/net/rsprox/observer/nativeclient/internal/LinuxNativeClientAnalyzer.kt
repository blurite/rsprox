package net.rsprox.observer.nativeclient.internal

import com.github.icedland.iced.x86.Mnemonic
import com.github.icedland.iced.x86.OpKind
import com.github.icedland.iced.x86.dec.Decoder
import net.rsprox.observer.analyzeClientLayout
import net.rsprox.observer.linux.ElfImage
import java.nio.file.Path

/** Recognizes ISAAC even when GCC folds the first four unseeded mixes into constants. */
internal fun locateLinuxNativeClient(path: Path): NativeClientPlan =
    analyzeClientLayout { analyzeLinuxNativeClient(path) }

private fun analyzeLinuxNativeClient(path: Path): NativeClientPlan {
    val matches =
        ElfImage.functions(path).filter { function ->
            val code = function.code
            // Cheap instruction-byte filter before decoding the small set of candidates.
            if (!(0 until code.size - 2).any { index ->
                    code[index] == 0xc1.toByte() &&
                        code[index + 1].toInt() and 0xf8 == 0xe0 &&
                        code[index + 2] == 11.toByte()
                }
            ) {
                return@filter false
            }
            val shifts = mutableSetOf<Pair<Int, Long>>()
            val constants = mutableSetOf<Int>()
            val decoder = Decoder(64, code, function.rva)
            var call = false
            var setsCount = false
            while (decoder.ip < function.rva + code.size) {
                val instruction = decoder.decode()
                if (instruction.isInvalid) return@filter false
                if (instruction.mnemonic in setOf(Mnemonic.SHL, Mnemonic.SHR) &&
                    instruction.op1Kind == OpKind.IMMEDIATE8
                ) {
                    shifts += instruction.mnemonic to instruction.getImmediate(1)
                }
                if (instruction.mnemonic == Mnemonic.MOV && instruction.op1Kind in IMMEDIATE_KINDS) {
                    val value = instruction.getImmediate(1).toInt()
                    constants += value
                    if (instruction.op0Kind == OpKind.MEMORY && value == ISAAC_WORDS) setsCount = true
                }
                if (instruction.mnemonic == Mnemonic.CALL && instruction.op0Kind == OpKind.NEAR_BRANCH64) call = true
            }
            shifts.containsAll(INITIALIZATION_SHIFTS) &&
                call &&
                setsCount &&
                (GOLDEN_RATIO_WORD in constants || constants.containsAll(PREMIXED_WORDS))
        }
    require(matches.size == 1) {
        "Cannot uniquely identify Linux native ISAAC initialization (${matches.size} candidates)."
    }
    val match = matches.single()
    require(match.rva in 0..Int.MAX_VALUE.toLong())
    return NativeClientPlan(match.rva.toInt(), match.code.copyOf(minOf(INITIALIZATION_PREFIX_BYTES, match.code.size)))
}

private const val ISAAC_WORDS = 256
private const val GOLDEN_RATIO_WORD = -0x61c88647
private const val INITIALIZATION_PREFIX_BYTES = 64
private val IMMEDIATE_KINDS = setOf(OpKind.IMMEDIATE32, OpKind.IMMEDIATE32TO64, OpKind.IMMEDIATE64)

// The eight ISAAC mixing words after four unseeded scrambles, before adding the supplied seed.
private val PREMIXED_WORDS =
    setOf(
        0x1367df5a,
        -0x6a26ffa7,
        -0x3ce9c1b5,
        0x0f421ad8,
        -0x26d5b588,
        -0x5ae5c3b7,
        -0x3b1015e5,
        0x30609119,
    )
private val INITIALIZATION_SHIFTS =
    setOf(
        Mnemonic.SHL to 11L,
        Mnemonic.SHR to 2L,
        Mnemonic.SHL to 8L,
        Mnemonic.SHR to 16L,
        Mnemonic.SHL to 10L,
        Mnemonic.SHR to 4L,
        Mnemonic.SHR to 9L,
    )
