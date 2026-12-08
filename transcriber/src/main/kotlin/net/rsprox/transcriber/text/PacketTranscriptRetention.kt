package net.rsprox.transcriber.text

import net.rsprox.shared.filters.PropertyFilter
import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet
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
    private var packetVisibilitySetting: Setting? = null
    private val propertyRules = IdentityHashMap<ChildProperty<*>, (PropertyFilterSet) -> Boolean>()
    private val otherPlayerUpdates = HashSet<ChildProperty<*>>()
    var hideEmpty: Setting? = null

    fun begin(hideWhen: Setting? = null) {
        packetFilter = null
        capturedPacket = null
        packetVisibilitySetting = hideWhen
        propertyRules.clear()
        otherPlayerUpdates.clear()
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

    fun actorIndex(
        index: Int,
        settings: SettingSet,
        hideSetting: Setting,
    ): Int {
        return if (!enabled && settings[hideSetting]) Int.MIN_VALUE else index
    }

    fun require(
        property: ChildProperty<*>,
        rule: (PropertyFilterSet) -> Boolean,
    ) {
        if (!enabled) return
        val previous = propertyRules[property]
        propertyRules[property] = if (previous == null) rule else { filters -> previous(filters) && rule(filters) }
    }

    fun markOtherPlayerUpdate(row: ChildProperty<*>) {
        otherPlayerUpdates += row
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
        projection: ServerTranscriptProjection?,
    ): List<RootProperty> {
        val consumer = monitor ?: return roots
        val packets =
            capturedPacket?.let(::listOf) ?: roots.map { root ->
                RetainedPropertyPacket(
                    root.prot,
                    packetFilter,
                    propertyRules,
                    hideEmpty,
                    otherPlayerUpdates.toSet(),
                ) { children.addAll(root.children) }
            }
        val hideWhen = packetVisibilitySetting
        begin()
        if (projection == null) {
            for (packet in packets) {
                consumer.onRetainedTranscript(cycle, RetainedTranscriptEntry(packet, hideWhen))
            }
            return emptyList()
        }
        return buildList {
            for (packet in packets) {
                consumer.onRetainedTranscript(cycle, RetainedTranscriptEntry(packet, hideWhen))
                addAll(projection.project(packet, hideWhen = hideWhen))
            }
        }
    }
}
