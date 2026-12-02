package net.rsprox.gui.diagnostics

import java.awt.EventQueue
import java.time.Instant
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean

internal class ErrorHistory(
    private val capacity: Int = 100,
) {
    private val entries = LinkedHashMap<Details, Entry>()
    private val listeners = CopyOnWriteArrayList<(Snapshot) -> Unit>()
    private val notificationPending = AtomicBoolean()
    private var nextId = 0L
    private var total = 0L

    fun record(
        time: Instant,
        level: String,
        source: String,
        thread: String,
        message: String,
        failure: Throwable?,
    ) {
        val details =
            Details(
                level,
                source,
                message.ifBlank { failure?.javaClass?.simpleName ?: level }.limit(2_000),
                failure?.stackTraceToString()?.limit(16_000),
            )
        synchronized(this) {
            val previous = entries.remove(details)
            entries[details] =
                if (previous == null) {
                    Entry(++nextId, details, time, time, thread, 1)
                } else {
                    previous.copy(lastSeen = time, thread = thread, occurrences = previous.occurrences + 1)
                }
            if (entries.size > capacity) {
                val iterator = entries.keys.iterator()
                iterator.next()
                iterator.remove()
            }
            total++
        }
        notifyListeners()
    }

    @Synchronized
    fun snapshot(): Snapshot = Snapshot(total, entries.values.toList().asReversed())

    fun clear() {
        synchronized(this) {
            entries.clear()
            total = 0
        }
        notifyListeners()
    }

    fun subscribe(listener: (Snapshot) -> Unit): AutoCloseable {
        check(EventQueue.isDispatchThread())
        listeners.add(listener)
        listener(snapshot())
        return AutoCloseable { listeners.remove(listener) }
    }

    private fun notifyListeners() {
        if (listeners.isEmpty() || !notificationPending.compareAndSet(false, true)) return
        EventQueue.invokeLater {
            notificationPending.set(false)
            val current = snapshot()
            listeners.forEach { it(current) }
        }
    }

    private fun String.limit(max: Int): String = if (length <= max) this else take(max) + "\n… (truncated)"

    data class Snapshot(
        val total: Long,
        val entries: List<Entry>,
    )

    data class Entry(
        val id: Long,
        val details: Details,
        val firstSeen: Instant,
        val lastSeen: Instant,
        val thread: String,
        val occurrences: Long,
    )

    data class Details(
        val level: String,
        val source: String,
        val message: String,
        val stackTrace: String?,
    )
}
