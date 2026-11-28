package net.rsprox.observer.internal

import net.rsprox.observer.ObservationEvent
import net.rsprox.observer.ObservationStatus
import java.io.IOException
import java.lang.Object
import java.util.ArrayDeque

/** Publishing never blocks a suspended client. Overflow terminates the observation. */
internal class EventMailbox(
    private val maximumBytes: Int,
) {
    sealed class Item {
        class Event(
            val event: ObservationEvent,
        ) : Item()

        class Status(
            val status: ObservationStatus,
            val message: String,
        ) : Item()
    }

    private val items = ArrayDeque<Item>()
    private var bytes = 0
    private var finished = false

    @Synchronized
    fun publish(item: Item) {
        if (finished) throw IOException("Observation consumer has stopped.")
        val cost = cost(item)
        if (cost > maximumBytes - bytes ||
            items.size >= 4096
        ) {
            throw IOException("Observation cannot keep up with client traffic.")
        }
        items.add(item)
        bytes += cost
        (this as Object).notifyAll()
    }

    @Synchronized
    fun take(): Item? {
        while (items.isEmpty() && !finished) (this as Object).wait()
        val item = items.poll() ?: return null
        bytes -= cost(item)
        return item
    }

    @Synchronized
    fun finish(discard: Boolean = false) {
        finished = true
        if (discard) {
            items.clear()
            bytes = 0
        }
        (this as Object).notifyAll()
    }

    private fun cost(item: Item): Int =
        when (item) {
            is Item.Status -> 0
            is Item.Event ->
                when (val event = item.event) {
                    is ObservationEvent.Bytes -> event.bytes.size
                    is ObservationEvent.Login -> 8192 + event.snapshot.masterIndexes.sumOf { it.size }
                    is ObservationEvent.Disconnected -> 0
                }
        }
}
