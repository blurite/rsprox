package net.rsprox.scrubber

import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanChannelDelta
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanChannelFull
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanSettingsDelta
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanSettingsFull

internal fun RecordingAliases.runeScapeClanChannel(message: ClanChannelFull): ClanChannelFull {
    val channel = message.channel ?: return message
    return message.copy(
        channel =
            channel.copy(
                discardedKey = clanId(channel.discardedKey),
                name = clan(channel.name),
                members = channel.members.map { it.copy(name = player(it.name)) },
            ),
    )
}

internal fun RecordingAliases.runeScapeClanChannel(message: ClanChannelDelta): ClanChannelDelta {
    require(message.unrecognizedRecordType == null) { "Unrecognized clan-channel record" }
    return message.copy(
        discardedKey = clanId(message.discardedKey),
        records =
            message.records.map { record ->
                when (record) {
                    is ClanChannelDelta.Add ->
                        record.copy(
                            name = player(record.name),
                            memberIdentity = memberId(record.memberIdentity),
                        )
                    is ClanChannelDelta.Member ->
                        record.copy(
                            name = player(record.name),
                            memberIdentity = memberId(record.memberIdentity),
                        )
                    is ClanChannelDelta.Header -> record.copy(name = clan(record.name))
                    else -> record
                }
            },
    )
}

internal fun RecordingAliases.runeScapeClanSettings(message: ClanSettingsFull): ClanSettingsFull {
    val settings = message.settings ?: return message
    return message.copy(
        settings =
            settings.copy(
                name = clan(settings.name),
                members = settings.members.map { it.copy(name = player(it.name)) },
                banned = settings.banned.map(::player),
                parameters =
                    settings.parameters.map { parameter ->
                        if (parameter is ClanSettingsFull.StringParameter) {
                            parameter.copy(value = redact(parameter.value))
                        } else {
                            parameter
                        }
                    },
            ),
    )
}

internal fun RecordingAliases.runeScapeClanSettings(message: ClanSettingsDelta): ClanSettingsDelta {
    require(message.unrecognizedRecordType == null) { "Unrecognized clan-settings record" }
    return message.copy(
        discardedKey = clanId(message.discardedKey),
        records =
            message.records.map { record ->
                when (record) {
                    is ClanSettingsDelta.AddName -> record.copy(name = player(record.name))
                    is ClanSettingsDelta.Name -> record.copy(name = clan(record.name))
                    is ClanSettingsDelta.StringParameter -> record.copy(value = redact(record.value))
                    else -> record
                }
            },
    )
}
