package net.rsprox.transcriber.rs3.text

import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerInfo
import net.rsprox.shared.filters.PropertyFilterSetStore
import net.rsprox.shared.property.PropertyTreeFormatter
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.property.string
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSetStore
import net.rsprox.transcriber.MessageConsumerContainer
import net.rsprox.transcriber.rs3.Rs3Transcriber
import net.rsprox.transcriber.rs3.interfaces.Rs3ClientPacketTranscriber
import net.rsprox.transcriber.rs3.interfaces.Rs3ServerPacketTranscriber
import net.rsprox.transcriber.rs3.state.Rs3SessionState
import net.rsprox.transcriber.text.MonitoredMessageConsumerContainer
import net.rsprox.transcriber.text.ServerTranscriptProjection
import net.rsprox.transcriber.text.isRegexSkipped

public class TextRs3Transcriber(
    private val sessionState: Rs3SessionState,
    private val consumers: MessageConsumerContainer,
    private val formatter: PropertyTreeFormatter,
    private val filterSetStore: PropertyFilterSetStore,
    private val settingSetStore: SettingSetStore,
) : Rs3Transcriber,
    Rs3ClientPacketTranscriber by TextRs3ClientPacketTranscriber(
        sessionState,
        filterSetStore,
        settingSetStore,
    ),
    Rs3ServerPacketTranscriber by TextRs3ServerPacketTranscriber(
        sessionState,
        filterSetStore,
        settingSetStore,
    ) {
    private val npcInfoTranscriber =
        TextRs3NpcInfoTranscriber(
            sessionState,
            filterSetStore,
            settingSetStore,
        )

    private val playerInfoTranscriber =
        TextRs3PlayerInfoTranscriber(
            sessionState,
            filterSetStore,
            settingSetStore,
        )

    private val monitoredConsumers = consumers as? MonitoredMessageConsumerContainer

    init {
        sessionState.retainedTranscript.monitor = monitoredConsumers?.retainedTranscriptMonitor
    }

    override fun npcInfo(message: NpcInfo) {
        npcInfoTranscriber.npcInfo(message)
    }

    override fun playerInfo(message: PlayerInfo) {
        playerInfoTranscriber.playerInfo(message)
    }

    override fun onTranscribeStart(): Boolean {
        val retention = sessionState.retainedTranscript
        val hideWhen =
            when {
                sessionState.isLobby -> Setting.HIDE_RS3_LOBBY
                sessionState.cycle == 0 -> Setting.SKIP_FIRST_TICK
                else -> null
            }
        if (!retention.enabled && hideWhen != null && settingSetStore.getActive()[hideWhen]) return false
        retention.begin(hideWhen)
        sessionState.setRoot()
        return true
    }

    override fun onTranscribeFailure(exception: Exception) {
        if (sessionState.root.isEmpty()) sessionState.setRoot()
        sessionState.root.last().string(
            "transcribeFailure",
            "${exception.javaClass.simpleName}: ${exception.message.orEmpty()}",
        )
    }

    override fun onTranscribeEnd() {
        val properties: List<RootProperty> = sessionState.root
        val retained = sessionState.retainedTranscript
        // A consumer callback may start another transcript. Do not iterate or clear its live roots.
        sessionState.root = mutableListOf()
        val cycle = sessionState.cycle
        val root =
            if (retained.enabled) {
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
    }
}
