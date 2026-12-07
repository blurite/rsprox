package net.rsprox.transcriber.text

import net.rsprox.shared.filters.PropertyFilter
import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.settings.Setting
import java.util.IdentityHashMap

/** Tracks the whole-packet rule during dispatch when a consumer requests retained data. */
internal class PacketTranscriptRetention {
    var monitor: RetainedTranscriptMonitor? = null
    val enabled: Boolean
        get() {
            return monitor != null
        }

    private var packetFilter: PropertyFilter? = null
    private var capturedPacket: RetainedServerPacket? = null
    private val propertyRules = IdentityHashMap<ChildProperty<*>, (PropertyFilterSet) -> Boolean>()
    var hideEmpty: Setting? = null

    fun begin() {
        packetFilter = null
        capturedPacket = null
        propertyRules.clear()
        hideEmpty = null
    }

    fun include(
        filter: PropertyFilter,
        active: PropertyFilterSet,
    ): Boolean {
        if (!enabled) return active[filter]
        packetFilter = filter
        return true
    }

    fun capture(packet: RetainedServerPacket) {
        capturedPacket = packet
    }

    fun require(
        property: ChildProperty<*>,
        rule: (PropertyFilterSet) -> Boolean,
    ) {
        if (!enabled) return
        val previous = propertyRules[property]
        propertyRules[property] = if (previous == null) rule else { filters -> previous(filters) && rule(filters) }
    }

    fun Property.appendWhen(
        filter: PropertyFilter,
        active: PropertyFilterSet,
        block: Property.() -> Unit,
    ) {
        appendWhen(active, { it[filter] }, block)
    }

    fun Property.appendWhen(
        active: PropertyFilterSet,
        rule: (PropertyFilterSet) -> Boolean,
        block: Property.() -> Unit,
    ) {
        if (!enabled && !rule(active)) return
        val start = children.size
        block()
        if (enabled) {
            for (index in start until children.size) require(children[index], rule)
        }
    }

    fun publish(
        cycle: Int,
        roots: List<RootProperty>,
        projection: ServerTranscriptProjection,
    ): List<RootProperty> {
        val consumer = monitor ?: return roots
        val packets =
            capturedPacket?.let(::listOf) ?: roots.map { root ->
                RetainedPropertyPacket(
                    root.prot,
                    packetFilter,
                    propertyRules,
                    hideEmpty,
                ) { children.addAll(root.children) }
            }
        begin()
        return buildList {
            for (packet in packets) {
                consumer.onRetainedTranscript(cycle, RetainedTranscriptEntry(packet))
                addAll(projection.project(packet))
            }
        }
    }
}
