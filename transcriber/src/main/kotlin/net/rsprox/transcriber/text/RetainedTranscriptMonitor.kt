package net.rsprox.transcriber.text

import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.PropertyTreeFormatter
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet
import java.util.IdentityHashMap

/** Optional capability of a session monitor that maintains its own bounded transcript history. */
public interface RetainedTranscriptMonitor {
    public val retainsTranscript: Boolean
        get() {
            return true
        }

    /** Whether the monitor also consumes projected properties through the legacy callback. */
    public val needsLegacyTranscript: Boolean
        get() {
            return true
        }

    public fun onRetainedTranscript(
        cycle: Int,
        entry: RetainedTranscriptEntry,
    )
}

public class RetainedTranscriptEntry internal constructor(
    private val packet: RetainedServerPacket,
    private val hideWhen: Setting? = null,
) {
    public val protocol: String
        get() {
            return packet.protocol
        }

    public val isRs3Lobby: Boolean
        get() = hideWhen == Setting.HIDE_RS3_LOBBY

    private val revealHideSetting = hideWhen.takeUnless { isRs3Lobby }

    public fun project(
        filters: PropertyFilterSet,
        settings: SettingSet,
        formatter: PropertyTreeFormatter,
        ignoreFilters: Boolean = false,
    ): List<RootProperty> {
        if (ignoreFilters) {
            return ServerTranscriptProjection(
                null,
                { settings },
                formatter,
            ).project(packet, hideWhen = revealHideSetting)
        }
        return projectFiltered(filters, settings, formatter, null)
    }

    public fun view(
        filters: PropertyFilterSet,
        settings: SettingSet,
        formatter: PropertyTreeFormatter,
        revealFiltered: Boolean,
    ): RetainedTranscriptView {
        val keys = IdentityHashMap<Property, TranscriptRowKey>()
        val record: TranscriptOriginRecorder = { row, origin -> keys[row] = TranscriptRowKey(origin) }
        val filtered = projectFiltered(filters, settings, formatter, record)
        if (!revealFiltered) return RetainedTranscriptView(filtered, keys, null)

        val visibleKeys = HashSet<TranscriptRowKey>()

        fun collectVisible(property: Property) {
            keys[property]?.let(visibleKeys::add)
            for (child in property.children) collectVisible(child)
        }
        for (root in filtered) collectVisible(root)
        // Enabling varbits can hide their Varp parent under a display setting.
        val keepVisibleVarp = packet is RetainedVarpChange && filtered.any { it.prot == packet.protocol }
        keys.clear()
        val revealed =
            ServerTranscriptProjection(
                null,
                { settings },
                formatter,
            ).project(packet, record, keepVisibleVarp, revealHideSetting)
        return RetainedTranscriptView(revealed, keys, visibleKeys)
    }

    private fun projectFiltered(
        filters: PropertyFilterSet,
        settings: SettingSet,
        formatter: PropertyTreeFormatter,
        record: TranscriptOriginRecorder?,
    ): List<RootProperty> {
        val regexFilters = filters.getRegexFilters()
        return ServerTranscriptProjection(filters, {
            settings
        }, formatter).project(packet, record, hideWhen = hideWhen).filterNot {
            it.isRegexSkipped(regexFilters, formatter)
        }
    }

    /** Includes hidden fields and charges large values against the history limit. */
    public val historyWeight: Int
        get() {
            val fields =
                when (packet) {
                    is RetainedPropertyPacket -> packet.fields.historyWeight()
                    is RetainedClientScript -> packet.historyWeight()
                    is RetainedZoneUpdate -> packet.historyWeight()
                    is RetainedVarpChange -> 3L + 4L * packet.varbits.size
                }
            // Reserve room for the packet, tick and stream in the table.
            return (fields + 3).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        }
}
