package net.rsprox.scrubber

import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupDelta
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupFull
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupMember

internal fun RecordingAliases.runeScapeGroup(message: PlayerGroupFull): PlayerGroupFull {
    val value = message.group ?: return message
    return message.copy(
        group =
            value.copy(
                displayName = group(value.displayName),
                members = value.members.map(::runeScapeGroupMember),
                bannedNames = value.bannedNames.map(::player),
                variables = value.variables.map(::runeScapeVariable),
            ),
    )
}

internal fun RecordingAliases.runeScapeGroup(message: PlayerGroupDelta): PlayerGroupDelta {
    require(message.unrecognizedRecordType == null) { "Unrecognized player-group record" }
    return message.copy(
        discardedKey = groupId(message.discardedKey),
        records =
            message.records.map { record ->
                when (record) {
                    is PlayerGroupDelta.AddMember -> record.copy(member = runeScapeGroupMember(record.member))
                    is PlayerGroupDelta.UpdateMember -> record.copy(member = runeScapeGroupMember(record.member))
                    is PlayerGroupDelta.AddBanned -> record.copy(name = player(record.name))
                    is PlayerGroupDelta.Variable -> record.copy(variable = runeScapeVariable(record.variable))
                    else -> record
                }
            },
    )
}

private fun RecordingAliases.runeScapeGroupMember(member: PlayerGroupMember): PlayerGroupMember {
    return member.copy(name = member.name?.let(::player), variables = member.variables.map(::runeScapeVariable))
}
