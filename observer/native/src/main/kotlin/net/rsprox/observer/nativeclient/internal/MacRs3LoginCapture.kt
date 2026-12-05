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

/** Lobby and game remain separate flows; only a newly initialized, validated pair may start either. */
internal class MacRs3LoginCapture(
    private val imageBase: Long,
    private val read: (Long, Int) -> ByteArray,
    private val plan: MacRs3Layout,
    private val closeMemory: () -> Unit,
) : LoginCapture {
    constructor(
        memory: MacBroker.Memory,
        plan: MacRs3Layout,
    ) : this(memory.imageBase, memory::read, plan, memory::close)

    private data class PairState(
        val outgoing: IsaacSnapshot,
        val incoming: IsaacSnapshot,
    )

    private class Connection(
        val baseline: Set<PairState>,
    ) {
        var peer: InetSocketAddress? = null
        var prefix = 0
    }

    override val networkApi = "pktap"
    override val requiresConnectionAddress = true
    override val loginRequestTypes = setOf(16, 19)
    override val captureOnLoginRequest = true
    private val connections = HashMap<Long, Connection>()
    private val captured = HashSet<PairState>()

    override fun loginStarted(connection: Long) {
        require(connections.size < MAX_CONNECTIONS && connection !in connections)
        connections[connection] = Connection(pairs())
    }

    override fun loginSent(
        connection: Long,
        endpoint: InetSocketAddress?,
        serverPrefixBytes: Int,
    ) {
        val stored = connections.getValue(connection)
        require(stored.peer == null && serverPrefixBytes in 0..MAX_PREFIX_BYTES)
        stored.peer = requireNotNull(endpoint)
        stored.prefix = serverPrefixBytes
    }

    override fun capture(connection: Long): LoginSnapshot {
        val stored = connections.getValue(connection)
        val peer = checkNotNull(stored.peer)
        val value =
            pairs().filter { it !in stored.baseline && it !in captured }.singleOrNull()
                ?: throw IOException("A unique, fresh native RS3 login cipher pair is not ready.")
        require(captured.size < MAX_SESSIONS) { "Too many native RS3 sessions in one client." }
        captured += value
        return LoginSnapshot(
            listOf(value.outgoing, value.incoming),
            0,
            peer.address.hostAddress,
            0,
            emptyList(),
            listOf("native.outgoing", "native.incoming"),
            incomingCipherIndex = 1,
            endpointPort = peer.port,
            serverPrefixBytes = stored.prefix,
        )
    }

    private fun pairs(): Set<PairState> {
        val values = HashSet<PairState>()
        for (root in plan.roots) {
            for (connection in plan.connections) {
                try {
                    sample(root, connection)?.let(values::add)
                } catch (_: IOException) {
                    // A detached lobby/old game root must not hide a new coherent connection.
                } catch (_: IllegalArgumentException) {
                    // A replaced pointer can also fail the broker's address bounds check.
                }
            }
        }
        return values
    }

    private fun sample(
        root: Long,
        connection: MacRs3Layout.Connection,
    ): PairState? {
        val pointers = ArrayList<Pair<Long, Long>>()

        fun follow(slot: Long): Long = pointer(slot).also { pointers += slot to it }
        val game = follow(imageBase + root)
        if (game == 0L || follow(game) != imageBase + plan.gameVtable) return null
        var owner = game
        for (offset in connection.pointers) {
            owner = follow(owner + offset)
            if (owner == 0L) return null
        }
        val firstPointer = follow(owner + connection.firstState)
        val secondPointer = follow(owner + connection.secondState)
        if (firstPointer == 0L || secondPointer == 0L || firstPointer == secondPointer) return null
        val first = read(firstPointer, STATE_BYTES)
        var second: ByteArray? = null
        var firstCheck: ByteArray? = null
        var secondCheck: ByteArray? = null
        try {
            second = read(secondPointer, STATE_BYTES)
            firstCheck = read(firstPointer, STATE_BYTES)
            secondCheck = read(secondPointer, STATE_BYTES)
            if (!first.contentEquals(firstCheck) ||
                !second.contentEquals(secondCheck) ||
                pointers.any { (slot, value) -> pointer(slot) != value }
            ) {
                return null
            }
            return pair(first, second)
        } finally {
            first.fill(0)
            second?.fill(0)
            firstCheck?.fill(0)
            secondCheck?.fill(0)
        }
    }

    private fun pointer(address: Long): Long = ByteBuffer.wrap(read(address, 8)).order(ByteOrder.LITTLE_ENDIAN).long

    private fun seed(bytes: ByteArray): IntArray {
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val remaining = buffer.int
        require(remaining in 0..WORDS)
        val results = IntArray(WORDS) { buffer.int }
        val memory = IntArray(WORDS) { buffer.int }
        return IsaacState(memory, results, buffer.int, buffer.int, buffer.int, remaining).loginSeed()
    }

    private fun pair(
        first: ByteArray,
        second: ByteArray,
    ): PairState? {
        var firstSeed: IntArray? = null
        var secondSeed: IntArray? = null
        return try {
            firstSeed = seed(first)
            secondSeed = seed(second)
            val outgoing =
                when {
                    firstSeed.indices.all { firstSeed[it] + INCOMING_OFFSET == secondSeed[it] } -> firstSeed
                    firstSeed.indices.all { secondSeed[it] + INCOMING_OFFSET == firstSeed[it] } -> secondSeed
                    else -> return null
                }
            PairState(
                IsaacSnapshot.seeded(outgoing),
                IsaacSnapshot.seeded(
                    IntArray(outgoing.size) {
                        outgoing[it] +
                            INCOMING_OFFSET
                    },
                ),
            )
        } catch (_: IllegalArgumentException) {
            null
        } finally {
            firstSeed?.fill(0)
            secondSeed?.fill(0)
        }
    }

    override fun disconnected(connection: Long) {
        connections.remove(connection)
    }

    override fun close() {
        connections.clear()
        captured.clear()
        closeMemory()
    }

    private companion object {
        const val WORDS = 256
        const val STATE_BYTES = (WORDS * 2 + 4) * Int.SIZE_BYTES
        const val INCOMING_OFFSET = 50
        const val MAX_CONNECTIONS = 64
        const val MAX_SESSIONS = 1024
        const val MAX_PREFIX_BYTES = 4 * 1024 * 1024
    }
}
