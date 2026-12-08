package net.rsprox.observer.nativeclient.internal

import net.rsprox.observer.IsaacSnapshot
import net.rsprox.observer.LoginCapture
import net.rsprox.observer.LoginSnapshot
import net.rsprox.observer.windows.WindowsStartupPlan
import java.net.InetSocketAddress
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap

/** Keeps initialized values, including when the client subsequently copies its temporary objects. */
internal class NativeLoginCapture(
    private val plan: NativeClientPlan,
    private val rs3: Boolean = false,
    override val networkApi: String = "classic",
    override val windowsStartup: WindowsStartupPlan? = null,
) : LoginCapture {
    override val loginRequestTypes: Set<Int> = if (rs3) setOf(16, 19) else setOf(16, 18)
    override val captureOnLoginRequest: Boolean = rs3

    override fun captureReady(connection: Long): Boolean = pair != null

    override val initializationRva: Long = plan.initializationRva.toLong()
    override val initializationPrefix: ByteArray get() = plan.initializationPrefix.copyOf()
    private val recent = ArrayDeque<Initialization>()
    private var pair: Pair<Initialization, Initialization>? = null
    private val connections = HashMap<Long, Connection>()
    private val verification = ConcurrentHashMap<LoginSnapshot, Pair<Initialization, Initialization>>()

    private class Initialization(
        val seed: IntArray,
        val snapshot: IsaacSnapshot,
    )

    private class Connection(
        val peer: InetSocketAddress,
        val serverPrefixBytes: Int,
    )

    override fun loginStarted(connection: Long) {
        recent.clear()
        pair = null
    }

    override fun initialized(
        seed: IntArray,
        state: ByteArray,
    ) {
        require(state.size == STATE_BYTES && seed.size == SEED_WORDS)
        val buffer = ByteBuffer.wrap(state).order(ByteOrder.LITTLE_ENDIAN)
        val remaining = buffer.int
        require(remaining == RESULT_WORDS) { "Native cipher was consumed before initialization capture." }
        val results = IntArray(RESULT_WORDS) { buffer.int }
        val memory = IntArray(RESULT_WORDS) { buffer.int }
        val snapshot = IsaacSnapshot(memory, results, buffer.int, buffer.int, buffer.int, remaining)
        val initialized = Initialization(seed.copyOf(), snapshot)
        val outgoing =
            recent.lastOrNull { previous ->
                previous.seed.indices.all { previous.seed[it] + INCOMING_SEED_OFFSET == seed[it] }
            }
        if (outgoing != null) pair = outgoing to initialized
        require(recent.size < MAX_INITIALIZATIONS) { "Too many native initializations before login." }
        recent.addLast(initialized)
    }

    override fun loginSent(
        connection: Long,
        endpoint: InetSocketAddress?,
        serverPrefixBytes: Int,
    ) {
        if (!rs3) checkNotNull(pair) { "Native login cipher pair was not initialized after the game handshake." }
        val peer = checkNotNull(endpoint) { "The native game's connection address was not captured." }
        require(connections.size < MAX_CONNECTIONS)
        connections[connection] = Connection(peer, serverPrefixBytes)
    }

    override fun capture(connection: Long): LoginSnapshot {
        val stored = checkNotNull(connections[connection]) { "Missing native connection cipher context." }
        val ciphers = checkNotNull(pair) { "Native login cipher pair is unavailable." }
        require(verification.size < MAX_CONNECTIONS)
        val snapshot =
            LoginSnapshot(
                listOf(ciphers.first.snapshot, ciphers.second.snapshot),
                0,
                stored.peer.address.hostAddress,
                0,
                emptyList(),
                listOf("native.outgoing", "native.incoming"),
                incomingCipherIndex = 1,
                endpointPort = stored.peer.port,
                serverPrefixBytes = stored.serverPrefixBytes,
            )
        verification[snapshot] = ciphers
        recent.clear()
        pair = null
        return snapshot
    }

    override fun validate(snapshot: LoginSnapshot) {
        val pair = checkNotNull(verification.remove(snapshot)) { "Native initialization verification is unavailable." }
        for (value in listOf(pair.first, pair.second)) {
            require(
                value.snapshot == IsaacSnapshot.seeded(value.seed),
            ) { "Native ISAAC initialization verification failed." }
            value.seed.fill(0)
        }
    }

    override fun disconnected(connection: Long) {
        connections.remove(connection)
        // The consumer may still be validating an earlier login event.
    }

    override fun close() {
        recent.clear()
        pair = null
        connections.clear()
    }

    private companion object {
        const val STATE_BYTES = 0x810
        const val SEED_WORDS = 4
        const val RESULT_WORDS = 256
        const val INCOMING_SEED_OFFSET = 50
        const val MAX_INITIALIZATIONS = 32
        const val MAX_CONNECTIONS = 1024
    }
}
