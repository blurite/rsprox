package net.rsprox.scrubber

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage
import net.rsprox.protocol.rs3.game.outgoing.model.account.CreateSuggestNameReply
import net.rsprox.protocol.rs3.game.outgoing.model.account.UpdateDob
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanChannelDelta
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanChannelFull
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanSettingsDelta
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanSettingsFull
import net.rsprox.protocol.rs3.game.outgoing.model.debug.DbFilterDebug
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupDelta
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupFull
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupVarps
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerInfo
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetText
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ConsoleFeedback
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.DoCheat
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.SiteSettings
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.Unnamed1
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.UpdateUid192
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.MessageGame
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.RunClientScript
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetMoveAction
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetPlayerOp
import net.rsprox.protocol.rs3.game.outgoing.model.selection.SetLocOpOverride
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageClanchannel
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageClanchannelSystem
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageFriendchannel
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePlayerGroup
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePrivate
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePrivateEcho
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePublic
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatClanchannel
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatFriendchat
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatPlayerGroup
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatPrivate
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatPrivateEcho
import net.rsprox.protocol.rs3.game.outgoing.model.social.SocialNetworkLogout
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendchatChannelFull
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendchatChannelSingleUser
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendlist
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateIgnorelist
import net.rsprox.protocol.rs3.game.outgoing.model.social.UrlOpen
import net.rsprox.protocol.rs3.game.outgoing.model.specific.NpcSaySpecific
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcStrLarge
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcStrSmall
import net.rsprox.protocol.rs3.game.outgoing.model.varclan.Varclan
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.TextCoord
import java.util.zip.CRC32

private const val UID_LENGTH = 24

internal fun RecordingAliases.scrubRuneScapeServer(
    message: IncomingServerGameMessage,
    localPlayerIndex: Int,
): IncomingServerGameMessage {
    return when (message) {
        is MessageClanchannel ->
            message.copy(
                sender = player(message.sender),
                message = redact(message.message),
            )
        is MessageClanchannelSystem ->
            message.copy(
                message = playerMentions(message.message),
            )
        is MessageFriendchannel ->
            message.copy(
                sender = player(message.sender),
                baseName = message.baseName?.let(::player),
                channelName = friendChat(message.channelName),
                message = redact(message.message),
            )
        is MessagePlayerGroup ->
            message.copy(
                sender = player(message.sender),
                message = redact(message.message),
            )
        is MessagePrivate ->
            message.copy(
                sender = player(message.sender),
                baseName = message.baseName?.let(::player),
                message = redact(message.message),
            )
        is MessagePrivateEcho ->
            message.copy(
                recipient = player(message.recipient),
                message = redact(message.message),
            )
        is MessagePublic ->
            message.copy(
                message = message.message?.let(::redact),
            )
        is MessageQuickchatClanchannel ->
            message.copy(
                sender = player(message.sender),
            )
        is MessageQuickchatFriendchat ->
            message.copy(
                sender = player(message.sender),
                baseName = message.baseName?.let(::player),
                channelName = friendChat(message.channelName),
            )
        is MessageQuickchatPlayerGroup ->
            message.copy(
                sender = player(message.sender),
            )
        is MessageQuickchatPrivate ->
            message.copy(
                sender = player(message.sender),
                baseName = message.baseName?.let(::player),
            )
        is MessageQuickchatPrivateEcho ->
            message.copy(
                recipient = player(message.recipient),
            )
        is CreateSuggestNameReply ->
            message.copy(
                name = player(message.name),
            )
        is UpdateDob ->
            message.copy(
                dateOfBirth = -1,
            )
        is UrlOpen ->
            message.copy(
                url = scrubUrl(message.url),
                preferredUrl = message.preferredUrl?.let(::scrubUrl),
            )
        is SocialNetworkLogout ->
            message.copy(
                url = scrubUrl(message.url),
            )
        is SiteSettings ->
            message.copy(
                settings = "",
            )
        is MessageGame ->
            message.copy(
                sender = message.sender?.let(::player),
                baseName = message.baseName?.let(::player),
                message = playerMentions(message.message),
            )
        is IfSetText -> IfSetText(message.combinedId, playerMentions(message.text))
        is VarcStrSmall -> VarcStrSmall(message.id, playerMentions(message.value))
        is VarcStrLarge -> VarcStrLarge(message.id, playerMentions(message.value))
        is Varclan ->
            message.copy(
                variable = runeScapeVariable(message.variable),
            )
        is NpcSaySpecific ->
            message.copy(
                text = playerMentions(message.text),
            )
        is TextCoord ->
            message.copy(
                text = playerMentions(message.text),
            )
        is SetPlayerOp ->
            message.copy(
                text = playerMentions(message.text),
            )
        is SetMoveAction ->
            message.copy(
                action = message.action?.let(::playerMentions),
            )
        is SetLocOpOverride ->
            message.copy(
                op = playerMentions(message.op),
            )
        is DoCheat ->
            message.copy(
                command = playerMentions(message.command),
            )
        is Unnamed1 ->
            message.copy(
                discardedText = message.discardedText?.let(::playerMentions),
            )
        is ConsoleFeedback ->
            message.copy(
                unusedText = playerMentions(message.unusedText),
                prefix = playerMentions(message.prefix),
                results = message.results.map(::playerMentions),
            )
        is PlayerInfo -> runeScapePlayerInfo(message, localPlayerIndex)
        is NpcInfo -> runeScapeNpcInfo(message)
        is ClanChannelFull -> runeScapeClanChannel(message)
        is ClanChannelDelta -> runeScapeClanChannel(message)
        is ClanSettingsFull -> runeScapeClanSettings(message)
        is ClanSettingsDelta -> runeScapeClanSettings(message)
        is PlayerGroupFull -> runeScapeGroup(message)
        is PlayerGroupDelta -> runeScapeGroup(message)
        is PlayerGroupVarps -> message.copy(variables = message.variables.map(::runeScapeVariable))
        is UpdateFriendlist -> runeScapeFriends(message)
        is UpdateIgnorelist -> runeScapeIgnores(message)
        is UpdateFriendchatChannelFull -> runeScapeFriendChat(message)
        is UpdateFriendchatChannelSingleUser ->
            message.copy(
                name = player(message.name),
                alias = message.alias?.let(::player),
            )
        is RunClientScript ->
            RunClientScript(
                message.id,
                message.types,
                message.values.map { if (it is String) playerMentions(it) else it },
            )
        is UpdateUid192 -> {
            val checksum = CRC32()
            checksum.update(ByteArray(UID_LENGTH))
            message.copy(uid = List(UID_LENGTH) { 0 }, crc = checksum.value.toInt(), valid = true)
        }
        is DbFilterDebug ->
            message.copy(
                title = message.title?.let(::playerMentions),
                filter = runeScapeDebugFilter(message.filter),
            )
        else -> message
    }
}
