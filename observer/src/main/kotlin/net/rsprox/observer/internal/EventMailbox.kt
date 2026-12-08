package net.rsprox.observer.internal

import net.rsprox.observer.ObservationDiagnostic
import net.rsprox.observer.ObservationEvent
import net.rsprox.observer.ObservationException
import net.rsprox.observer.ObservationFailureKind
import net.rsprox.observer.ObservationStage
import net.rsprox.observer.ObservationStatus
import java.io.IOException
import java.lang.Object
import java.util.ArrayDeque

/** Publishing never blocks a suspended client. Overflow terminates the observation. */
internal class EventMailbox(
    private val maximumBytes: Int,
) {
    sealed class Item {
        class Diagnostic(
            val diagnostic: ObservationDiagnostic,
        ) : Item()

        class Event(
            val event: ObservationEvent,
            val validateLogin: (() -> Unit)? = null,
        ) : Item()

        class Recovering(
            val diagnostic: ObservationDiagnostic,
            val message: String,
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
            throw ObservationException(ObservationFailureKind.CAPTURE_LOSS, ObservationStage.CAPTURING_TRAFFIC)
        }
        items.add(item)
        bytes += cost
        (this as Object).notifyAll()
    }

    /** A terminal failure must remain deliverable even when the traffic queue is full. */
    @Synchronized
    fun fail(diagnostic: ObservationDiagnostic) {
        items.clear()
        bytes = 0
        items.add(Item.Diagnostic(diagnostic))
        items.add(Item.Status(ObservationStatus.FAILED, "${diagnostic.kind.summary} ${diagnostic.kind.nextStep}"))
        finished = true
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
            is Item.Status, is Item.Diagnostic, is Item.Recovering -> 0
            is Item.Event ->
                when (val event = item.event) {
                    is ObservationEvent.Bytes -> event.bytes.size
                    is ObservationEvent.Login -> 8192 + event.snapshot.masterIndexes.sumOf { it.size }
                    is ObservationEvent.Disconnected -> 0
                }
        }
}
