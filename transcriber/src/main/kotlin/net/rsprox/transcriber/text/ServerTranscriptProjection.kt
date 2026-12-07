package net.rsprox.transcriber.text

import net.rsprox.shared.filters.PropertyFilter
import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet

internal class ServerTranscriptProjection(
    private val filters: PropertyFilterSet,
    private val activeSettings: () -> SettingSet,
) {
    fun project(packet: RetainedServerPacket): List<RootProperty> {
        return when (packet) {
            is RetainedPropertyPacket -> projectProperties(packet)
            is RetainedVarpChange -> projectVarp { packet }
            is RetainedZoneUpdate -> visibleZoneRows(packet, packet.submessages.filter { filters[it.filter] })
        }
    }

    private fun projectProperties(packet: RetainedPropertyPacket): List<RootProperty> {
        if (packet.filter != null && !filters[packet.filter]) return emptyList()
        val fields = packet.fields.visibleFields(filters)
        if (fields.isEmpty() && packet.hideEmpty?.let { activeSettings()[it] } == true) return emptyList()
        return listOf(packet.visibleRow(fields))
    }

    /** The streaming text path only constructs the enabled submessages. */
    fun projectZone(capture: (include: (PropertyFilter) -> Boolean) -> RetainedZoneUpdate): List<RootProperty> {
        val packet = capture(filters::get)
        return visibleZoneRows(packet, packet.submessages)
    }

    private fun visibleZoneRows(
        packet: RetainedZoneUpdate,
        submessages: List<EnclosedZoneSubmessage>,
    ): List<RootProperty> {
        return if (filters[PropertyFilter.ZONE_HEADER]) {
            listOf(packet.visibleRow(submessages))
        } else {
            submessages.map(EnclosedZoneSubmessage::visibleRow)
        }
    }

    /** The streaming text path only needs to derive varbits when it will show them. */
    fun projectVarp(capture: (includeVarbits: Boolean) -> RetainedVarpChange): List<RootProperty> {
        val showVarps = filters[PropertyFilter.VARP]
        val showVarbits = filters[PropertyFilter.VARBITS]
        if (!showVarps && !showVarbits) return emptyList()

        val packet = capture(showVarbits)
        if (!showVarbits) return listOf(packet.visibleRow(emptyList()))

        // Legacy output applies both varp display settings when varbits are enabled.
        val settings = activeSettings()
        val sameValue = settings[Setting.HIDE_SAME_VALUE_VARPS] && packet.oldValue == packet.newValue
        val explainedByVarbits =
            settings[Setting.HIDE_UNNECESSARY_VARPS] && packet.varbits.isNotEmpty() && packet.remainingBits == 0
        return if (showVarps && !sameValue && !explainedByVarbits) {
            listOf(packet.visibleRow(packet.varbits))
        } else {
            packet.varbits.map(VarbitChange::visibleRow)
        }
    }
}
