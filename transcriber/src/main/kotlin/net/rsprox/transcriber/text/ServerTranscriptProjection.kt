package net.rsprox.transcriber.text

import net.rsprox.shared.filters.PropertyFilter
import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.property.OmitFilteredPropertyTreeFormatter
import net.rsprox.shared.property.PropertyTreeFormatter
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet

internal class ServerTranscriptProjection(
    private val filters: PropertyFilterSet?,
    private val activeSettings: () -> SettingSet,
    private val formatter: PropertyTreeFormatter? = null,
) {
    fun project(
        packet: RetainedServerPacket,
        recordOrigin: TranscriptOriginRecorder? = null,
        keepVisibleVarp: Boolean = false,
        hideWhen: Setting? = null,
    ): List<RootProperty> {
        if (hideWhen != null && activeSettings()[hideWhen]) return emptyList()
        val rows =
            when (packet) {
                is RetainedPropertyPacket -> projectProperties(packet, recordOrigin)
                is RetainedClientScript -> {
                    if (!includes(PropertyFilter.RUNCLIENTSCRIPT)) return emptyList()
                    val valueFormatters = (formatter as? OmitFilteredPropertyTreeFormatter)?.propertyFormatterCollection
                    listOf(packet.visibleRow(activeSettings(), valueFormatters, recordOrigin))
                }
                is RetainedVarpChange -> projectVarp(recordOrigin, keepVisibleVarp) { packet }
                is RetainedZoneUpdate ->
                    visibleZoneRows(
                        packet,
                        packet.submessages.filter { includes(it.filter) },
                        recordOrigin,
                    )
            }
        if (filters == null) {
            for (row in rows) row.revealOmittedFields()
        }
        return rows
    }

    private fun projectProperties(
        packet: RetainedPropertyPacket,
        recordOrigin: TranscriptOriginRecorder?,
    ): List<RootProperty> {
        if (packet.filter != null && !includes(packet.filter)) return emptyList()
        val settings = activeSettings()
        val hiddenFields =
            if (packet.otherPlayerUpdates.isNotEmpty() && settings[Setting.PLAYER_INFO_LOCAL_PLAYER_ONLY]) {
                packet.otherPlayerUpdates
            } else {
                emptySet()
            }
        val fields = packet.fields.visibleFields(filters, recordOrigin, settings, hiddenFields)
        if (fields.isEmpty() && packet.hideEmpty?.let { settings[it] } == true) return emptyList()
        return listOf(packet.visibleRow(fields).also { recordOrigin?.invoke(it, packet) })
    }

    /** The streaming text path only constructs the enabled submessages. */
    fun projectZone(capture: (include: (PropertyFilter) -> Boolean) -> RetainedZoneUpdate): List<RootProperty> {
        val packet = capture(::includes)
        return visibleZoneRows(packet, packet.submessages)
    }

    private fun visibleZoneRows(
        packet: RetainedZoneUpdate,
        submessages: List<EnclosedZoneSubmessage>,
        recordOrigin: TranscriptOriginRecorder? = null,
    ): List<RootProperty> {
        val settings = activeSettings()
        return if (includes(PropertyFilter.ZONE_HEADER)) {
            listOf(packet.visibleRow(submessages, settings, recordOrigin))
        } else {
            submessages.map { it.visibleRow(settings, recordOrigin) }
        }
    }

    /** The streaming text path only needs to derive varbits when it will show them. */
    fun projectVarp(
        recordOrigin: TranscriptOriginRecorder? = null,
        keepVisibleVarp: Boolean = false,
        capture: (includeVarbits: Boolean) -> RetainedVarpChange,
    ): List<RootProperty> {
        val showVarps = includes(PropertyFilter.VARP)
        val showVarbits = includes(PropertyFilter.VARBITS)
        if (!showVarps && !showVarbits) return emptyList()

        val packet = capture(showVarbits)
        if (!showVarbits) return listOf(packet.visibleRow(emptyList(), recordOrigin))
        if (keepVisibleVarp) return listOf(packet.visibleRow(packet.varbits, recordOrigin))

        // Legacy output applies both varp display settings when varbits are enabled.
        val settings = activeSettings()
        val sameValue = settings[Setting.HIDE_SAME_VALUE_VARPS] && packet.oldValue == packet.newValue
        val explainedByVarbits =
            settings[Setting.HIDE_UNNECESSARY_VARPS] && packet.varbits.isNotEmpty() && packet.remainingBits == 0
        return if (showVarps && !sameValue && !explainedByVarbits) {
            listOf(packet.visibleRow(packet.varbits, recordOrigin))
        } else {
            packet.varbits.map { it.visibleRow(recordOrigin) }
        }
    }

    private fun includes(filter: PropertyFilter): Boolean {
        return filters?.get(filter) ?: true
    }
}
