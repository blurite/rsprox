package net.rsprox.transcriber.text

import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.property.PropertyTreeFormatter
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.settings.SettingSet

/** Optional capability of a session monitor that maintains its own bounded transcript history. */
public interface RetainedTranscriptMonitor {
    public fun onRetainedTranscript(
        cycle: Int,
        entry: RetainedTranscriptEntry,
    )
}

public class RetainedTranscriptEntry internal constructor(
    private val packet: RetainedServerPacket,
) {
    public val protocol: String
        get() {
            return packet.protocol
        }

    public fun project(
        filters: PropertyFilterSet,
        settings: SettingSet,
        formatter: PropertyTreeFormatter,
    ): List<RootProperty> {
        val regexFilters = filters.getRegexFilters()
        return ServerTranscriptProjection(filters) { settings }.project(packet).filterNot {
            it.isRegexSkipped(regexFilters, formatter)
        }
    }
}
