package net.rsprox.observer

import net.rsprot.crypto.cipher.StreamCipher

/** Complete ISAAC context; creating a cipher never consumes or shares the captured arrays. */
public class IsaacSnapshot(
    memory: IntArray,
    results: IntArray,
    private val accumulator: Int,
    private val lastResult: Int,
    private val counter: Int,
    public val remaining: Int,
) {
    private val memory = memory.copyOf()
    private val results = results.copyOf()

    init {
        require(memory.size == 256 && results.size == 256)
        require(remaining in 0..256)
    }

    public fun cipher(): StreamCipher =
        IsaacState(
            memory.copyOf(),
            results.copyOf(),
            accumulator,
            lastResult,
            counter,
            remaining,
        )

    override fun equals(other: Any?): Boolean =
        other is IsaacSnapshot &&
            remaining == other.remaining &&
            accumulator == other.accumulator &&
            lastResult == other.lastResult &&
            counter == other.counter &&
            memory.contentEquals(other.memory) &&
            results.contentEquals(other.results)

    override fun hashCode(): Int {
        var hash = memory.contentHashCode()
        hash = 31 * hash + results.contentHashCode()
        hash = 31 * hash + accumulator
        hash = 31 * hash + lastResult
        hash = 31 * hash + counter
        return 31 * hash + remaining
    }

    public companion object {
        public fun seeded(seed: IntArray): IsaacSnapshot {
            val state = IsaacState.seeded(seed)
            return IsaacSnapshot(
                state.memory,
                state.results,
                state.accumulator,
                state.lastResult,
                state.counter,
                state.remaining,
            )
        }
    }
}

public class IsaacState(
    public val memory: IntArray,
    public val results: IntArray,
    public var accumulator: Int,
    public var lastResult: Int,
    public var counter: Int,
    public var remaining: Int,
) : StreamCipher {
    /** Validated rewind for passive capture which may occur after initial opcodes were consumed. */
    public fun loginSeed(): IntArray = IsaacRewind.seed(this)

    override fun nextInt(): Int {
        if (remaining == 0) {
            generate()
            remaining = 256
        }
        return results[--remaining]
    }

    private fun generate() {
        lastResult += ++counter
        for (index in memory.indices) {
            val value = memory[index]
            accumulator = accumulator xor
                when (index and 3) {
                    0 -> accumulator shl 13
                    1 -> accumulator ushr 6
                    2 -> accumulator shl 2
                    else -> accumulator ushr 16
                }
            accumulator += memory[(index + 128) and 255]
            val next = memory[(value ushr 2) and 255] + accumulator + lastResult
            memory[index] = next
            lastResult = memory[(next ushr 10) and 255] + value
            results[index] = lastResult
        }
    }

    public companion object {
        public fun seeded(seed: IntArray): IsaacState {
            require(seed.size <= 256)
            val state = IsaacState(IntArray(256), IntArray(256), 0, 0, 0, 256)
            seed.copyInto(state.results)
            val mix = IntArray(8) { 0x9e3779b9.toInt() }

            fun scramble() {
                mix[0] = mix[0] xor (mix[1] shl 11)
                mix[3] += mix[0]
                mix[1] += mix[2]
                mix[1] = mix[1] xor (mix[2] ushr 2)
                mix[4] += mix[1]
                mix[2] += mix[3]
                mix[2] = mix[2] xor (mix[3] shl 8)
                mix[5] += mix[2]
                mix[3] += mix[4]
                mix[3] = mix[3] xor (mix[4] ushr 16)
                mix[6] += mix[3]
                mix[4] += mix[5]
                mix[4] = mix[4] xor (mix[5] shl 10)
                mix[7] += mix[4]
                mix[5] += mix[6]
                mix[5] = mix[5] xor (mix[6] ushr 4)
                mix[0] += mix[5]
                mix[6] += mix[7]
                mix[6] = mix[6] xor (mix[7] shl 8)
                mix[1] += mix[6]
                mix[7] += mix[0]
                mix[7] = mix[7] xor (mix[0] ushr 9)
                mix[2] += mix[7]
                mix[0] += mix[1]
            }
            repeat(4) { scramble() }
            for (input in listOf(state.results, state.memory)) {
                for (offset in 0 until 256 step 8) {
                    for (index in mix.indices) mix[index] += input[offset + index]
                    scramble()
                    mix.copyInto(state.memory, offset)
                }
            }
            state.generate()
            return state
        }
    }
}
