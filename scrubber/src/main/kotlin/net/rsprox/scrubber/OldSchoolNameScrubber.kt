package net.rsprox.scrubber

import net.rsprot.protocol.message.IncomingGameMessage
import net.rsprox.protocol.game.incoming.model.clan.AffinedClanSettingsAddBannedFromChannel
import net.rsprox.protocol.game.incoming.model.clan.AffinedClanSettingsSetMutedFromChannel
import net.rsprox.protocol.game.incoming.model.clan.ClanChannelKickUser
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatJoinLeave
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatKick
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatSetRank
import net.rsprox.protocol.game.incoming.model.messaging.MessagePublic
import net.rsprox.protocol.game.incoming.model.misc.user.HiscoreRequest
import net.rsprox.protocol.game.incoming.model.misc.user.SendSnapshot
import net.rsprox.protocol.game.incoming.model.resumed.ResumePNameDialog
import net.rsprox.protocol.game.incoming.model.social.FriendListAdd
import net.rsprox.protocol.game.incoming.model.social.FriendListDel
import net.rsprox.protocol.game.incoming.model.social.IgnoreListAdd
import net.rsprox.protocol.game.incoming.model.social.IgnoreListDel
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelDelta
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelFull
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsDelta
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsFull
import net.rsprox.protocol.game.outgoing.model.clan.MessageClanChannel
import net.rsprox.protocol.game.outgoing.model.clan.MessageClanChannelSystem
import net.rsprox.protocol.game.outgoing.model.friendchat.MessageFriendChannel
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelFull
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelFullV2
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelSingleUser
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.AppearanceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetText
import net.rsprox.protocol.game.outgoing.model.misc.client.UrlOpen
import net.rsprox.protocol.game.outgoing.model.misc.player.MessageGame
import net.rsprox.protocol.game.outgoing.model.misc.player.RunClientScript
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateTradingPost
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateTradingPostV2
import net.rsprox.protocol.game.outgoing.model.social.MessagePrivate
import net.rsprox.protocol.game.outgoing.model.social.MessagePrivateEcho
import net.rsprox.protocol.game.outgoing.model.social.UpdateFriendList
import net.rsprox.protocol.game.outgoing.model.social.UpdateIgnoreList
import net.rsprox.protocol.game.incoming.model.messaging.MessagePrivate as ClientMessagePrivate

/**
 * Replaces structured names, chat text and social identifiers in decoded Old School packets.
 *
 * Use one instance per recording, from a single thread. Unhandled packet types pass through as-is.
 * The caller is responsible for other recording metadata and fields that can contain free text.
 */
public class OldSchoolNameScrubber private constructor(
    private val localPlayerIndex: Int,
    private val aliases: RecordingAliases,
) {
    public fun scrubClient(message: IncomingGameMessage): IncomingGameMessage {
        return with(aliases) {
            when (message) {
                is AffinedClanSettingsAddBannedFromChannel -> {
                    AffinedClanSettingsAddBannedFromChannel(
                        player(message.name),
                        message.clanId,
                        message.memberIndex,
                    )
                }
                is AffinedClanSettingsSetMutedFromChannel -> {
                    AffinedClanSettingsSetMutedFromChannel(
                        player(message.name),
                        message.clanId,
                        message.memberIndex,
                        message.muted,
                    )
                }
                is ClanChannelKickUser -> {
                    ClanChannelKickUser(
                        player(message.name),
                        message.clanId,
                        message.memberIndex,
                    )
                }
                is FriendChatJoinLeave -> FriendChatJoinLeave(message.name?.let(::player))
                is FriendChatKick -> FriendChatKick(player(message.name))
                is FriendChatSetRank -> FriendChatSetRank(player(message.name), message.rank)
                is FriendListAdd -> FriendListAdd(player(message.name))
                is FriendListDel -> FriendListDel(player(message.name))
                is IgnoreListAdd -> IgnoreListAdd(player(message.name))
                is IgnoreListDel -> IgnoreListDel(player(message.name))
                is ClientMessagePrivate -> {
                    ClientMessagePrivate(player(message.name), redact(message.message))
                }
                is MessagePublic -> {
                    MessagePublic(
                        message.type,
                        message.colour,
                        message.effect,
                        redact(message.message),
                        message.pattern,
                        message.clanType,
                    )
                }
                is HiscoreRequest -> HiscoreRequest(message.type, message.requestId, player(message.name))
                is SendSnapshot -> SendSnapshot(player(message.name), message.ruleId, message.mute)
                is ResumePNameDialog -> ResumePNameDialog(player(message.name))
                else -> message
            }
        }
    }

    public fun scrubServer(message: IncomingServerGameMessage): IncomingServerGameMessage {
        return with(aliases) {
            when (message) {
                is PlayerInfoV2 -> playerInfo(message, localPlayerIndex)
                is NpcInfo -> npcInfo(message)
                is UpdateFriendList -> friendList(message)
                is UpdateIgnoreList -> ignoreList(message)
                is UpdateFriendChatChannelFull -> friendChatFull(message)
                is UpdateFriendChatChannelFullV2 -> friendChatFull(message)
                is UpdateFriendChatChannelSingleUser -> friendChatSingleUser(message)
                is ClanChannelFull -> clanChannelFull(message)
                is ClanChannelDelta -> clanChannelDelta(message)
                is ClanSettingsFull -> clanSettingsFull(message)
                is ClanSettingsDelta -> clanSettingsDelta(message)
                is IfSetText -> {
                    IfSetText(message.interfaceId, message.componentId, playerMentions(message.text))
                }
                is RunClientScript -> scriptArguments(message)
                is UrlOpen -> UrlOpen(scrubUrl(message.url))
                is UpdateTradingPost -> tradingPost(message)
                is UpdateTradingPostV2 -> tradingPost(message)
                is MessagePrivate -> {
                    MessagePrivate(
                        player(message.sender),
                        message.worldId,
                        message.worldMessageCounter,
                        message.chatCrownType,
                        redact(message.message),
                    )
                }
                is MessagePrivateEcho -> {
                    MessagePrivateEcho(player(message.recipient), redact(message.message))
                }
                is MessageFriendChannel -> {
                    MessageFriendChannel(
                        player(message.sender),
                        friendChat(message.channelName),
                        message.worldId,
                        message.worldMessageCounter,
                        message.chatCrownType,
                        redact(message.message),
                    )
                }
                is MessageClanChannel -> {
                    MessageClanChannel(
                        message.clanType,
                        player(message.name),
                        message.worldId,
                        message.worldMessageCounter,
                        message.chatCrownType,
                        redact(message.message),
                    )
                }
                is MessageClanChannelSystem -> {
                    MessageClanChannelSystem(
                        message.clanType,
                        message.worldId,
                        message.worldMessageCounter,
                        playerMentions(message.message),
                    )
                }
                is MessageGame -> {
                    val name = message.name?.let(::player)
                    val text = playerMentions(message.message)
                    if (name == null) {
                        MessageGame(message.type, text)
                    } else {
                        MessageGame(message.type, name, text)
                    }
                }
                else -> message
            }
        }
    }

    private fun collectNames(message: IncomingGameMessage) {
        when (message) {
            is NpcInfo, is IfSetText, is RunClientScript, is MessageClanChannelSystem -> Unit
            is MessageGame -> message.name?.let(aliases::player)
            is IncomingServerGameMessage -> scrubServer(message)
            else -> scrubClient(message)
        }
    }

    public companion object {
        /**
         * Collects structured names and appearances before any packets are rewritten, so an earlier
         * chat message can use the same alias as a later appearance or friend list entry.
         *
         * Known player names receive a readable word-pair alias shared across appearances and
         * social packets. Only keyed fingerprints are retained.
         * Supply [knownPlayerNames] for any names obtained outside the packet stream.
         */
        public fun forRecording(
            localPlayerIndex: Int,
            packets: Sequence<IncomingGameMessage>,
            knownPlayerNames: Sequence<String> = emptySequence(),
        ): OldSchoolNameScrubber {
            require(localPlayerIndex in 0..2047) {
                "Invalid Old School local player index"
            }
            val aliases = RecordingAliases()
            val scrubber = OldSchoolNameScrubber(localPlayerIndex, aliases)
            for (packet in packets) {
                if (packet is PlayerInfoV2) {
                    for ((index, update) in packet.updates) {
                        for (block in update.extensions()) {
                            if (block is AppearanceExtendedInfo) {
                                aliases.observePlayer(index, block.name, localPlayerIndex)
                            }
                        }
                    }
                } else {
                    scrubber.collectNames(packet)
                }
            }
            for (name in knownPlayerNames) {
                if (name.isNotBlank()) {
                    aliases.player(name)
                }
            }
            aliases.finishCollecting()
            return scrubber
        }
    }
}
