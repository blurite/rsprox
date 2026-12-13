package net.rsprox.scrubber

import net.rsprox.protocol.rs3.common.TypedVariable
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.NpcMask
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.OpaqueExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo

internal fun PlayerUpdateType.runeScapeExtensions(): List<PlayerExtendedInfo> {
    return when (this) {
        is PlayerUpdateType.HighResolutionIdle -> extendedInfo
        is PlayerUpdateType.HighResolutionMovement -> extendedInfo
        is PlayerUpdateType.LowResolutionToHighResolution -> extendedInfo
        else -> emptyList()
    }
}

internal fun RecordingAliases.runeScapePlayerInfo(
    info: PlayerInfo,
    localIndex: Int,
): PlayerInfo {
    val updates =
        info.updates.mapValues { (index, update) ->
            val blocks =
                update.runeScapeExtensions().map { block ->
                    runeScapePlayerExtension(block, index == localIndex)
                }
            when (update) {
                is PlayerUpdateType.HighResolutionIdle -> update.copy(extendedInfo = blocks)
                is PlayerUpdateType.HighResolutionMovement -> update.copy(extendedInfo = blocks)
                is PlayerUpdateType.LowResolutionToHighResolution -> update.copy(extendedInfo = blocks)
                else -> update
            }
        }
    return PlayerInfo(updates, info.movementPasses, info.extensionBlocks)
}

private fun RecordingAliases.runeScapePlayerExtension(
    block: PlayerExtendedInfo,
    local: Boolean,
): PlayerExtendedInfo {
    return when (block) {
        is PlayerExtendedInfo.Appearance -> {
            val name = if (local) RecordingAliases.LOCAL_PLAYER_NAME else player(block.name)
            block.copy(name = name)
        }
        is PlayerExtendedInfo.UndecodedAppearance -> error("An undecoded RS3 appearance cannot be scrubbed.")
        is PlayerExtendedInfo.SayV1 -> block.copy(text = playerMentions(block.text))
        is PlayerExtendedInfo.SayV2 -> block.copy(text = playerMentions(block.text))
        is PlayerExtendedInfo.Variables -> block.copy(entries = block.entries.map(::runeScapePlayerVariable))
        else -> block
    }
}

private fun RecordingAliases.runeScapePlayerVariable(
    variable: PlayerExtendedInfo.Variable,
): PlayerExtendedInfo.Variable {
    val value = variable.value
    return if (value is PlayerExtendedInfo.VariableValue.StringValue) {
        variable.copy(value = value.copy(value = playerMentions(value.value)))
    } else {
        variable
    }
}

internal fun RecordingAliases.runeScapeNpcInfo(info: NpcInfo): NpcInfo {
    return NpcInfo(
        info.updates.mapValues { (_, update) -> runeScapeNpcUpdate(update) },
        info.coordinateBits,
        info.retained.map { it.copy(movement = runeScapeNpcUpdate(it.movement)) },
        info.additions,
        info.terminatedAdditions,
        info.extensionBlocks,
    )
}

private fun RecordingAliases.runeScapeNpcUpdate(update: NpcUpdateType): NpcUpdateType {
    val blocks =
        when (update) {
            is NpcUpdateType.Active -> update.extendedInfo
            is NpcUpdateType.Add -> update.extendedInfo
            else -> return update
        }.map { block ->
            when (block) {
                is NpcMask.Text -> block.copy(text = playerMentions(block.text))
                is NpcMask.Variables -> block.copy(variables = block.variables.map(::runeScapeVariable))
                is OpaqueExtendedInfo -> error("Opaque RS3 NPC info cannot be scrubbed.")
                else -> block
            }
        }
    return when (update) {
        is NpcUpdateType.Active -> update.copy(extendedInfo = blocks)
        is NpcUpdateType.Add -> update.copy(extendedInfo = blocks)
        else -> update
    }
}

internal fun RecordingAliases.runeScapeVariable(variable: TypedVariable): TypedVariable {
    return variable.copy(value = runeScapeValue(variable.value))
}

internal fun RecordingAliases.runeScapeValue(value: TypedVariable.Value): TypedVariable.Value {
    return if (value is TypedVariable.StringValue) {
        value.copy(value = playerMentions(value.value))
    } else {
        value
    }
}
