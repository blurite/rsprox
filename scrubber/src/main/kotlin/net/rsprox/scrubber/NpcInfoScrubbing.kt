package net.rsprox.scrubber

import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SayExtendedInfo

internal fun RecordingAliases.npcInfo(info: NpcInfo): NpcInfo {
    val updates =
        info.updates.mapValues { (_, update) ->
            when (update) {
                is NpcUpdateType.Active -> update.copy(extendedInfo = scrubNpcSpeech(update.extendedInfo))
                is NpcUpdateType.LowResolutionToHighResolution -> {
                    update.copy(extendedInfo = scrubNpcSpeech(update.extendedInfo))
                }
                else -> update
            }
        }
    return info.copy(updates = updates)
}

private fun RecordingAliases.scrubNpcSpeech(blocks: List<ExtendedInfo>): List<ExtendedInfo> {
    if (blocks.none { block -> block is SayExtendedInfo }) {
        return blocks
    }
    return blocks.map { block ->
        if (block is SayExtendedInfo) {
            scrubSay(block)
        } else {
            block
        }
    }
}
