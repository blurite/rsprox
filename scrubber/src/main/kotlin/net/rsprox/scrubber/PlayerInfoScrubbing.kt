package net.rsprox.scrubber

import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.AppearanceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.ChatExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.LegacyChatExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SayExtendedInfo

internal fun PlayerUpdateType.extensions(): List<ExtendedInfo> {
    return when (this) {
        is PlayerUpdateType.HighResolutionIdle -> extendedInfo
        is PlayerUpdateType.HighResolutionMovement -> extendedInfo
        is PlayerUpdateType.LowResolutionToHighResolution -> extendedInfo
        else -> emptyList()
    }
}

internal fun OldSchoolAliases.playerInfo(
    info: PlayerInfoV2,
    localPlayerIndex: Int,
): PlayerInfoV2 {
    val updates =
        info.updates.mapValues { (index, update) ->
            val blocks = update.extensions()
            if (blocks.isEmpty()) {
                return@mapValues update
            }

            val local = index == localPlayerIndex
            val scrubbed =
                blocks.map { block ->
                    scrubPlayerExtension(block, local)
                }
            when (update) {
                is PlayerUpdateType.HighResolutionIdle -> update.copy(extendedInfo = scrubbed)
                is PlayerUpdateType.HighResolutionMovement -> update.copy(extendedInfo = scrubbed)
                is PlayerUpdateType.LowResolutionToHighResolution -> update.copy(extendedInfo = scrubbed)
                else -> update
            }
        }
    return info.copy(updates = updates)
}

private fun OldSchoolAliases.scrubPlayerExtension(
    block: ExtendedInfo,
    local: Boolean,
): ExtendedInfo {
    return when (block) {
        is AppearanceExtendedInfo -> {
            val name =
                if (local) {
                    OldSchoolAliases.LOCAL_PLAYER_NAME
                } else {
                    player(block.name)
                }
            block.copy(name = name)
        }
        is ChatExtendedInfo -> block.copy(text = redact(block.text))
        is SayExtendedInfo -> scrubSay(block)
        is LegacyChatExtendedInfo -> block.copy(payload = byteArrayOf())
        else -> block
    }
}

internal fun OldSchoolAliases.scrubSay(block: SayExtendedInfo): SayExtendedInfo {
    return SayExtendedInfo(playerMentions(block.text))
}

internal fun redact(text: String): String {
    if (text.isEmpty()) {
        return text
    }
    return "[redacted]"
}
