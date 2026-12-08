package net.rsprox.transcriber.text

import net.rsprox.cache.api.Cache
import net.rsprox.cache.api.CacheProvider
import net.rsprox.shared.filters.PropertyFilterSetStore
import net.rsprox.shared.property.OmitFilteredPropertyTreeFormatter
import net.rsprox.shared.property.PropertyTreeFormatter
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSetStore
import net.rsprox.transcriber.MessageConsumerContainer
import net.rsprox.transcriber.Transcriber
import net.rsprox.transcriber.interfaces.ClientPacketTranscriber
import net.rsprox.transcriber.interfaces.NpcInfoTranscriber
import net.rsprox.transcriber.interfaces.PlayerInfoTranscriber
import net.rsprox.transcriber.interfaces.ServerPacketTranscriber
import net.rsprox.transcriber.state.SessionState

public class TextTranscriber private constructor(
    private val sessionState: SessionState,
    cacheProvider: CacheProvider,
    private val consumers: MessageConsumerContainer,
    private val formatter: PropertyTreeFormatter,
    private val filterSetStore: PropertyFilterSetStore,
    private val settingSetStore: SettingSetStore,
) : Transcriber,
    ClientPacketTranscriber by TextClientPacketTranscriber(
        sessionState,
        cacheProvider.get(),
        filterSetStore,
        settingSetStore,
    ),
    ServerPacketTranscriber by TextServerPacketTranscriber(
        sessionState,
        cacheProvider.get(),
        filterSetStore,
        settingSetStore,
        (formatter as OmitFilteredPropertyTreeFormatter).propertyFormatterCollection, // Unsafe but works for now
    ),
    PlayerInfoTranscriber by TextPlayerInfoTranscriber(
        sessionState,
        cacheProvider.get(),
        filterSetStore,
        settingSetStore,
    ),
    NpcInfoTranscriber by TextNpcInfoTranscriber(
        sessionState,
        cacheProvider.get(),
        filterSetStore,
        settingSetStore,
    ) {
    public constructor(
        cacheProvider: CacheProvider,
        sessionState: SessionState,
        consumers: MessageConsumerContainer,
        formatter: PropertyTreeFormatter,
        filters: PropertyFilterSetStore,
        settings: SettingSetStore,
    ) : this(
        sessionState,
        cacheProvider,
        consumers,
        formatter,
        filters,
        settings,
    )

    override val cache: Cache = cacheProvider.get()
    private val monitoredConsumers = consumers as? MonitoredMessageConsumerContainer

    init {
        sessionState.retainedTranscript.monitor = monitoredConsumers?.retainedTranscriptMonitor
    }

    override fun onTranscribeStart(): Boolean {
        val retention = sessionState.retainedTranscript
        val hideWhen = if (sessionState.cycle == 0) Setting.SKIP_FIRST_TICK else null
        if (!retention.enabled && hideWhen != null && settingSetStore.getActive()[hideWhen]) return false
        retention.begin(hideWhen)
        sessionState.setRoot()
        return true
    }

    override fun onTranscribeEnd() {
        val retained = sessionState.retainedTranscript
        val properties = sessionState.root
        val cycle = sessionState.cycle
        val root =
            if (retained.enabled) {
                sessionState.root = mutableListOf()
                val projection =
                    if (monitoredConsumers?.needsLegacyTranscript != false) {
                        ServerTranscriptProjection(filterSetStore.getActive(), settingSetStore::getActive, formatter)
                    } else {
                        null
                    }
                retained.publish(cycle, properties, projection)
            } else {
                properties
            }
        for (property in root) {
            if (property.isRegexSkipped(filterSetStore.getActive().getRegexFilters(), formatter)) continue
            consumers.publish(formatter, cycle, property)
        }
        properties.clear()
    }
}
