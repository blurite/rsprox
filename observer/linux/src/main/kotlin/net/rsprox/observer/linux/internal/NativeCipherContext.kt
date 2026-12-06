package net.rsprox.observer.linux.internal

/** Fresh initialization snapshots; no live heap references survive a native initializer return. */
internal class NativeCipherContext {
    data class Initialization(
        val seed: IntArray,
        val state: ByteArray,
    )

    private val recent = ArrayList<Initialization>()
    private var pair: List<Initialization>? = null
    val ready: Boolean get() = pair != null

    fun initialized(
        seed: IntArray,
        state: ByteArray,
    ) {
        require(seed.size == SEED_WORDS && state.size == STATE_BYTES)
        require(recent.size < MAX_INITIALIZATIONS) { "Too many native initializations before login." }
        val value = Initialization(seed, state)
        recent
            .lastOrNull { previous -> previous.seed.indices.all { previous.seed[it] + INCOMING_OFFSET == seed[it] } }
            ?.let { pair = listOf(it, value) }
        recent += value
    }

    fun take(): List<Initialization> =
        checkNotNull(pair) { "Native cipher pair is unavailable." }.also {
            recent.clear()
            pair = null
        }

    fun clear() {
        recent.clear()
        pair = null
    }

    companion object {
        const val SEED_WORDS = 4
        const val STATE_BYTES = 0x810
        private const val MAX_INITIALIZATIONS = 32
        private const val INCOMING_OFFSET = 50
    }
}
