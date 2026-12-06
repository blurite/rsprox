package net.rsprox.observer

/** Reconstructs initialization only after verifying that a live snapshot is mathematically coherent. */
internal object IsaacRewind {
    fun seed(source: IsaacState): IntArray {
        require(
            source.counter in 1..MAX_LOGIN_BLOCKS && source.remaining in 0..WORDS,
        ) { "ISAAC login state is unavailable." }
        val memory = source.memory.copyOf()
        var a = source.accumulator
        var b = source.lastResult
        var c = source.counter
        var first = true
        while (c != 0) {
            for (index in WORDS - 1 downTo 0) {
                if (first) require(source.results[index] == b) { "ISAAC changed during memory capture." }
                val next = memory[index]
                val value = b - memory[(next ushr 10) and MASK]
                val lookup = (value ushr 2) and MASK
                b = next - (if (lookup == index) value else memory[lookup]) - a
                memory[index] = value
                val mixed = a - memory[(index + WORDS / 2) and MASK]
                val amount = GENERATION_SHIFTS[index and 3]
                a = undoXor(mixed, kotlin.math.abs(amount), amount > 0)
            }
            b -= c--
            first = false
        }
        require(a == 0 && b == 0) { "ISAAC initialization does not match." }
        val blocks =
            Array(WORDS / MIX_WORDS) { index -> memory.copyOfRange(index * MIX_WORDS, (index + 1) * MIX_WORDS) }
        val firstPass = Array(blocks.size) { IntArray(MIX_WORDS) }
        for (index in 1 until blocks.size) {
            val before = unscramble(blocks[index])
            for (word in 0 until MIX_WORDS) firstPass[index][word] = before[word] - blocks[index - 1][word]
        }
        val before = unscramble(blocks[0])
        for (word in 0 until MIX_WORDS) firstPass[0][word] = before[word] - firstPass.last()[word]
        val start = startingMix()
        val seed = IntArray(WORDS)
        for (index in firstPass.indices) {
            val prior = if (index == 0) start else firstPass[index - 1]
            val input = unscramble(firstPass[index])
            for (word in 0 until MIX_WORDS) seed[index * MIX_WORDS + word] = input[word] - prior[word]
        }
        require(seed.drop(LOGIN_SEED_WORDS).all { it == 0 }) { "ISAAC is not a four-word login context." }
        val initial = IsaacState.seeded(seed.copyOf(LOGIN_SEED_WORDS))
        // Reversibility alone is insufficient: regenerate and verify both current arrays and scalars.
        repeat((source.counter - 1) * WORDS) { initial.nextInt() }
        if (source.counter > 1) {
            initial.nextInt()
            initial.remaining++
        }
        require(
            initial.memory.contentEquals(source.memory) &&
                initial.results.contentEquals(source.results) &&
                initial.accumulator == source.accumulator &&
                initial.lastResult == source.lastResult &&
                initial.counter == source.counter,
        ) {
            "ISAAC initialization verification failed."
        }
        return seed.copyOf(LOGIN_SEED_WORDS)
    }

    private fun undoXor(
        value: Int,
        amount: Int,
        left: Boolean,
    ): Int {
        var result = value
        var shift = amount
        while (shift < Int.SIZE_BITS) {
            result = result xor if (left) value shl shift else value ushr shift
            shift += amount
        }
        return result
    }

    private fun unscramble(input: IntArray): IntArray {
        val values = input.copyOf()
        for (index in MIX_WORDS - 1 downTo 0) {
            val next = (index + 1) and MIX_MASK
            values[next] -= values[(index + 2) and MIX_MASK]
            values[(index + 3) and MIX_MASK] -= values[index]
            val shift = INITIALIZATION_SHIFTS[index]
            values[index] = values[index] xor if (shift > 0) values[next] shl shift else values[next] ushr -shift
        }
        return values
    }

    private fun startingMix(): IntArray {
        val values = IntArray(MIX_WORDS) { GOLDEN_RATIO }
        repeat(4) {
            for (index in values.indices) {
                val next = (index + 1) and MIX_MASK
                val shift = INITIALIZATION_SHIFTS[index]
                values[index] = values[index] xor if (shift > 0) values[next] shl shift else values[next] ushr -shift
                values[(index + 3) and MIX_MASK] += values[index]
                values[next] += values[(index + 2) and MIX_MASK]
            }
        }
        return values
    }

    private const val WORDS = 256
    private const val MASK = WORDS - 1
    private const val MIX_WORDS = 8
    private const val MIX_MASK = MIX_WORDS - 1
    private const val LOGIN_SEED_WORDS = 4
    private const val MAX_LOGIN_BLOCKS = 4096
    private const val GOLDEN_RATIO = 0x9e3779b9.toInt()
    private val GENERATION_SHIFTS = intArrayOf(13, -6, 2, -16)
    private val INITIALIZATION_SHIFTS = intArrayOf(11, -2, 8, -16, 10, -4, 8, -9)
}
