package net.rsprox.observer.internal.macos

import net.rsprox.observer.ObservationException
import net.rsprox.observer.ObservationFailureKind
import net.rsprox.observer.ObservationStage
import java.util.TreeMap

/** TCP sequence ordering, consistent retransmissions, and bounded out-of-order storage. */
internal class TcpStream(
    private val budget: TrafficBudget,
    private val deliver: (ByteArray) -> Unit,
) : AutoCloseable {
    private var origin: Long? = null
    private var next = 0L
    private var finish: Long? = null
    private val pending = TreeMap<Long, ByteArray>()
    private val history = ByteArray(HISTORY_BYTES)
    private var gapSince = 0L
    val finished: Boolean get() = finish == next
    val hasGap: Boolean get() = pending.isNotEmpty() || (finish != null && finish != next)

    fun accept(
        sequence: Long,
        flags: Int,
        payload: ByteArray,
    ) {
        val syn = flags and SYN != 0
        if (syn) {
            val start = (sequence + 1) and UINT_MASK
            require(origin == null || origin == start) { "TCP connection sequence changed." }
            origin = start
        }
        val base =
            origin
                ?: throw ObservationException(ObservationFailureKind.CAPTURE_LOSS, ObservationStage.CAPTURING_TRAFFIC)
        // Unwrap relative to the next byte, including sessions that transfer more than 4 GiB.
        val wire = (sequence + if (syn) 1 else 0) and UINT_MASK
        val position = next + (wire - ((base + next) and UINT_MASK)).toInt().toLong()
        if (flags and FIN != 0) {
            val end = position + payload.size
            require(end >= 0) { "Invalid TCP close sequence." }
            require(finish == null || finish == end) { "Conflicting TCP close sequence." }
            finish = end
        }
        if (payload.isNotEmpty()) {
            require(
                position >= 0 && position <= next + budget.maximum,
            ) { "TCP capture has a sequence gap." }
            var start = position
            val end = position + payload.size
            val overlapStart = maxOf(start, next - HISTORY_BYTES)
            val overlapEnd = minOf(end, next)
            for (offset in overlapStart until overlapEnd) {
                require(history[(offset % HISTORY_BYTES).toInt()] == payload[(offset - position).toInt()]) {
                    "Conflicting TCP retransmission."
                }
            }
            start = maxOf(start, next)
            while (start < end) {
                val prior = pending.floorEntry(start)
                if (prior != null && prior.key + prior.value.size > start) {
                    val overlap = minOf(end, prior.key + prior.value.size)
                    for (offset in start until overlap) {
                        require(prior.value[(offset - prior.key).toInt()] == payload[(offset - position).toInt()]) {
                            "Conflicting pending TCP bytes."
                        }
                    }
                    start = overlap
                } else {
                    val following = pending.ceilingKey(start) ?: end
                    val stop = minOf(end, following)
                    val count = (stop - start).toInt()
                    require(pending.size < MAX_SEGMENTS) { "Too many out-of-order TCP segments." }
                    budget.reserve(count)
                    pending[start] = payload.copyOfRange((start - position).toInt(), (stop - position).toInt())
                    start = stop
                }
            }
            while (pending.firstKeyOrNull() == next) {
                val bytes = pending.pollFirstEntry().value
                budget.release(bytes.size)
                bytes.forEachIndexed { index, byte -> history[((next + index) % HISTORY_BYTES).toInt()] = byte }
                next += bytes.size
                deliver(bytes)
            }
        }
        require(finish == null || next <= checkNotNull(finish)) { "TCP bytes followed a close." }
        if (hasGap && gapSince == 0L) gapSince = System.nanoTime()
        if (!hasGap) gapSince = 0L
    }

    fun checkGap() {
        if (gapSince != 0L &&
            System.nanoTime() - gapSince > GAP_TIMEOUT_NANOS
        ) {
            throw ObservationException(ObservationFailureKind.CAPTURE_LOSS, ObservationStage.CAPTURING_TRAFFIC)
        }
    }

    override fun close() {
        pending.values.forEach { budget.release(it.size) }
        pending.clear()
    }

    private fun <V> TreeMap<Long, V>.firstKeyOrNull(): Long? = if (isEmpty()) null else firstKey()

    private companion object {
        const val SYN = 2
        const val FIN = 1
        const val UINT_MASK = 0xffff_ffffL
        const val HISTORY_BYTES = 65_536
        const val MAX_SEGMENTS = 4096
        const val GAP_TIMEOUT_NANOS = 5_000_000_000L
    }
}

internal class TrafficBudget(
    val maximum: Int,
) {
    private var bytes = 0

    fun reserve(count: Int) {
        require(count >= 0 && count <= maximum - bytes) { "macOS traffic buffering limit exceeded." }
        bytes += count
    }

    fun release(count: Int) {
        check(count in 0..bytes)
        bytes -= count
    }
}
