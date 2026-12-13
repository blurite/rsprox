package net.rsprox.scrubber

import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelDelta
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelDelta.ClanChannelDeltaAddUserEvent
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelDelta.ClanChannelDeltaEvent
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelDelta.ClanChannelDeltaUpdateBaseSettingsEvent
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelDelta.ClanChannelDeltaUpdateUserDetailsEvent
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelDelta.ClanChannelDeltaUpdateUserDetailsV2Event
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelFull
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsDelta
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsDelta.ClanSettingsDeltaAddBannedUpdate
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsDelta.ClanSettingsDeltaAddMemberUpdate
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsDelta.ClanSettingsDeltaAddMemberV2Update
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsDelta.ClanSettingsDeltaSetClanNameUpdate
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsDelta.ClanSettingsDeltaSetStringSettingUpdate
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsDelta.ClanSettingsDeltaUpdate
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsFull

internal fun OldSchoolAliases.clanChannelFull(message: ClanChannelFull): ClanChannelFull {
    val update = message.update as? ClanChannelFull.ClanChannelFullJoinUpdate ?: return message
    val members =
        update.members.map { member ->
            ClanChannelFull.ClanMember(
                player(member.name),
                member.rank,
                member.world,
                member.discardedBoolean,
            )
        }
    return ClanChannelFull(
        message.clanType,
        ClanChannelFull.ClanChannelFullJoinUpdate(
            clanId(update.clanHash),
            update.updateNum,
            clan(update.clanName),
            update.discardedBoolean,
            update.kickRank,
            update.talkRank,
            members,
            update.version,
            update.useBase37Names,
        ),
    )
}

internal fun OldSchoolAliases.clanChannelDelta(message: ClanChannelDelta): ClanChannelDelta {
    return ClanChannelDelta(
        message.clanType,
        clanId(message.clanHash),
        message.updateNum,
        message.events.map(::clanChannelEvent),
    )
}

private fun OldSchoolAliases.clanChannelEvent(event: ClanChannelDeltaEvent): ClanChannelDeltaEvent {
    return when (event) {
        is ClanChannelDeltaAddUserEvent -> {
            ClanChannelDeltaAddUserEvent(player(event.name), event.world, event.rank)
        }
        is ClanChannelDeltaUpdateUserDetailsEvent -> {
            ClanChannelDeltaUpdateUserDetailsEvent(
                event.index,
                player(event.name),
                event.rank,
                event.world,
            )
        }
        is ClanChannelDeltaUpdateUserDetailsV2Event -> {
            ClanChannelDeltaUpdateUserDetailsV2Event(
                event.index,
                player(event.name),
                event.rank,
                event.world,
            )
        }
        is ClanChannelDeltaUpdateBaseSettingsEvent -> {
            val name = event.clanName
            if (name == null) {
                event
            } else {
                ClanChannelDeltaUpdateBaseSettingsEvent(clan(name), event.talkRank, event.kickRank)
            }
        }
        else -> event
    }
}

internal fun OldSchoolAliases.clanSettingsFull(message: ClanSettingsFull): ClanSettingsFull {
    val update = message.update as? ClanSettingsFull.ClanSettingsFullJoinUpdate ?: return message
    return ClanSettingsFull(
        message.clanType,
        ClanSettingsFull.ClanSettingsFullJoinUpdate(
            updateNum = update.updateNum,
            creationTime = update.creationTime,
            clanName = clan(update.clanName),
            allowUnaffined = update.allowUnaffined,
            talkRank = update.talkRank,
            kickRank = update.kickRank,
            lootshareRank = update.lootshareRank,
            coinshareRank = update.coinshareRank,
            affinedMembers = update.affinedMembers.map(::clanMember),
            bannedMembers =
                update.bannedMembers.map { member ->
                    ClanSettingsFull.BannedClanMember(
                        memberId(member.hash),
                        member.name?.let(::player),
                    )
                },
            settings =
                update.settings.map { setting ->
                    if (setting is ClanSettingsFull.StringClanSetting) {
                        ClanSettingsFull.StringClanSetting(setting.id, redact(setting.value))
                    } else {
                        setting
                    }
                },
            hasAffinedHashes = update.flags and ClanSettingsFull.FLAG_HAS_AFFINED_HASHES != 0,
            hasAffinedDisplayNames = update.flags and ClanSettingsFull.FLAG_HAS_AFFINED_DISPLAY_NAMES != 0,
        ),
    )
}

private fun OldSchoolAliases.clanMember(
    member: ClanSettingsFull.AffinedClanMember,
): ClanSettingsFull.AffinedClanMember {
    val name = member.name?.let(::player)
    val hash = memberId(member.hash)
    return if (name == null) {
        ClanSettingsFull.AffinedClanMember(
            hash,
            member.rank,
            member.extraInfo,
            member.joinRuneDay,
            member.muted,
        )
    } else {
        ClanSettingsFull.AffinedClanMember(
            hash,
            name,
            member.rank,
            member.extraInfo,
            member.joinRuneDay,
            member.muted,
        )
    }
}

internal fun OldSchoolAliases.clanSettingsDelta(message: ClanSettingsDelta): ClanSettingsDelta {
    return ClanSettingsDelta(
        message.clanType,
        clanId(message.owner),
        message.updateNum,
        message.updates.map(::clanSettingsUpdate),
    )
}

private fun OldSchoolAliases.clanSettingsUpdate(update: ClanSettingsDeltaUpdate): ClanSettingsDeltaUpdate {
    return when (update) {
        is ClanSettingsDeltaAddBannedUpdate -> {
            ClanSettingsDeltaAddBannedUpdate(
                memberId(update.hash),
                update.name?.let(::player),
            )
        }
        is ClanSettingsDeltaAddMemberUpdate -> {
            ClanSettingsDeltaAddMemberUpdate(
                memberId(update.hash),
                update.name?.let(::player),
            )
        }
        is ClanSettingsDeltaAddMemberV2Update -> {
            ClanSettingsDeltaAddMemberV2Update(
                memberId(update.hash),
                update.name?.let(::player),
                update.joinRuneDay,
            )
        }
        is ClanSettingsDeltaSetClanNameUpdate -> ClanSettingsDeltaSetClanNameUpdate(clan(update.clanName))
        is ClanSettingsDeltaSetStringSettingUpdate -> {
            ClanSettingsDeltaSetStringSettingUpdate(
                update.setting,
                redact(update.value),
            )
        }
        else -> update
    }
}
