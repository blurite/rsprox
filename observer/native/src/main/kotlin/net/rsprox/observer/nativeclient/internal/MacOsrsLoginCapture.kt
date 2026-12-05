package net.rsprox.observer.nativeclient.internal

import net.rsprox.observer.IsaacSnapshot
import net.rsprox.observer.IsaacState
import net.rsprox.observer.LoginCapture
import net.rsprox.observer.LoginSnapshot
import net.rsprox.observer.macos.MacBroker
import java.io.IOException
import java.net.InetSocketAddress
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Passive, coherent samples are rewound and verified against ISAAC before entering the decoder. */
internal class MacOsrsLoginCapture(
    private val imageBase: Long,
    private val read: (Long, Int) -> ByteArray,
    private val plan: MacOsrsLayout,
    private val closeMemory: () -> Unit,
) : LoginCapture {
    constructor(memory: MacBroker.Memory, plan: MacOsrsLayout) :
        this(memory.imageBase, memory::read, plan, memory::close)

    override val networkApi = "pktap"
    override val requiresConnectionAddress = true
    private val peers = HashMap<Long, InetSocketAddress>()
    private var previous: IsaacSnapshot? = null

    override fun loginSent(
        connection: Long,
        endpoint: InetSocketAddress?,
        serverPrefixBytes: Int,
    ) {
        require(peers.size < MAX_CONNECTIONS)
        peers[connection] = requireNotNull(endpoint)
    }

    override fun capture(connection: Long): LoginSnapshot {
        val candidates =
            plan.roots
                .mapNotNull { root ->
                    val game = pointer(imageBase + root)
                    if (game == 0L) return@mapNotNull null
                    val owner = game + plan.ownerOffset
                    if (pointer(owner) != imageBase + plan.ownerVtable) return@mapNotNull null
                    val client = pointer(owner + plan.connectionOffset)
                    if (client == 0L) return@mapNotNull null
                    val sample = read(client + plan.stateOffset, PAIR_BYTES)
                    if (!sample.contentEquals(read(client + plan.stateOffset, PAIR_BYTES)) ||
                        pointer(owner + plan.connectionOffset) != client ||
                        pointer(imageBase + root) != game
                    ) {
                        return@mapNotNull null
                    }
                    val seed = outgoingSeed(sample) ?: return@mapNotNull null
                    try {
                        val outgoing = IsaacSnapshot.seeded(seed)
                        if (outgoing == previous) return@mapNotNull null
                        outgoing to IsaacSnapshot.seeded(IntArray(seed.size) { seed[it] + INCOMING_OFFSET })
                    } finally {
                        seed.fill(0)
                    }
                }.distinct()
        val (outgoing, incoming) =
            candidates.singleOrNull()
                ?: throw IOException("A unique, coherent native login cipher pair is not ready.")
        previous = outgoing
        val peer = peers.getValue(connection)
        return LoginSnapshot(
            listOf(outgoing, incoming),
            0,
            peer.address.hostAddress,
            0,
            emptyList(),
            listOf("native.outgoing", "native.incoming"),
            incomingCipherIndex = 1,
            endpointPort = peer.port,
        )
    }

    override fun disconnected(connection: Long) {
        peers.remove(connection)
    }

    override fun close() {
        peers.clear()
        previous = null
        closeMemory()
    }

    private fun pointer(address: Long): Long = ByteBuffer.wrap(read(address, 8)).order(ByteOrder.LITTLE_ENDIAN).long

    private fun seed(buffer: ByteBuffer): IntArray {
        val remaining = buffer.int
        require(remaining in 0..WORDS)
        val results = IntArray(WORDS) { buffer.int }
        val state = IntArray(WORDS) { buffer.int }
        return IsaacState(state, results, buffer.int, buffer.int, buffer.int, remaining).loginSeed()
    }

    private fun outgoingSeed(sample: ByteArray): IntArray? {
        var first: IntArray? = null
        var second: IntArray? = null
        return try {
            val buffer = ByteBuffer.wrap(sample).order(ByteOrder.LITTLE_ENDIAN)
            first = seed(buffer)
            second = seed(buffer)
            when {
                first.indices.all { first[it] + INCOMING_OFFSET == second[it] } -> first.copyOf()
                first.indices.all { second[it] + INCOMING_OFFSET == first[it] } -> second.copyOf()
                else -> null
            }
        } catch (_: IllegalArgumentException) {
            null
        } finally {
            first?.fill(0)
            second?.fill(0)
            sample.fill(0)
        }
    }

    private companion object {
        const val WORDS = 256
        const val STATE_BYTES = (WORDS * 2 + 4) * Int.SIZE_BYTES
        const val PAIR_BYTES = STATE_BYTES * 2
        const val INCOMING_OFFSET = 50
        const val MAX_CONNECTIONS = 64
    }
}
