package net.rsprox.scrubber

import net.rsprox.protocol.game.outgoing.model.friendchat.FriendChatChannelFullJoinUpdate
import net.rsprox.protocol.game.outgoing.model.friendchat.FriendChatChannelFullJoinUpdate.FriendChatEntry
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelFull
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelFullV2
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelSingleUser
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateTradingPost
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateTradingPostV2
import net.rsprox.protocol.game.outgoing.model.social.UpdateFriendList
import net.rsprox.protocol.game.outgoing.model.social.UpdateIgnoreList

internal fun OldSchoolAliases.friendList(message: UpdateFriendList): UpdateFriendList {
    val friends =
        message.friends.map { friend ->
            val name = player(friend.name)
            val previousName = friend.previousName?.let(::player)
            when (friend) {
                is UpdateFriendList.OnlineFriend -> {
                    UpdateFriendList.OnlineFriend(
                        friend.added,
                        name,
                        previousName,
                        friend.worldId,
                        friend.rank,
                        friend.properties,
                        "",
                        friend.worldName,
                        friend.platform,
                        friend.worldFlags,
                    )
                }
                is UpdateFriendList.OfflineFriend -> {
                    UpdateFriendList.OfflineFriend(
                        friend.added,
                        name,
                        previousName,
                        friend.rank,
                        friend.properties,
                        "",
                    )
                }
            }
        }
    return UpdateFriendList(friends)
}

internal fun OldSchoolAliases.ignoreList(message: UpdateIgnoreList): UpdateIgnoreList {
    val ignores =
        message.ignores.map { entry ->
            val name = player(entry.name)
            when (entry) {
                is UpdateIgnoreList.AddedIgnoredEntry -> {
                    UpdateIgnoreList.AddedIgnoredEntry(
                        name,
                        entry.previousName?.let(::player),
                        "",
                        entry.added,
                    )
                }
                is UpdateIgnoreList.RemovedIgnoredEntry -> UpdateIgnoreList.RemovedIgnoredEntry(name)
            }
        }
    return UpdateIgnoreList(ignores)
}

internal fun OldSchoolAliases.friendChatFull(message: UpdateFriendChatChannelFull): UpdateFriendChatChannelFull {
    val update = message.updateType as? UpdateFriendChatChannelFull.JoinUpdate ?: return message
    return UpdateFriendChatChannelFull(
        UpdateFriendChatChannelFull.JoinUpdate(
            player(update.channelOwner),
            friendChat(update.channelName),
            update.kickRank,
            friendChatEntries(update),
        ),
    )
}

internal fun OldSchoolAliases.friendChatFull(message: UpdateFriendChatChannelFullV2): UpdateFriendChatChannelFullV2 {
    val update = message.updateType as? UpdateFriendChatChannelFullV2.JoinUpdate ?: return message
    return UpdateFriendChatChannelFullV2(
        UpdateFriendChatChannelFullV2.JoinUpdate(
            player(update.channelOwner),
            friendChat(update.channelName),
            update.kickRank,
            friendChatEntries(update),
        ),
    )
}

private fun OldSchoolAliases.friendChatEntries(update: FriendChatChannelFullJoinUpdate): List<FriendChatEntry> {
    return update.entries.map { entry ->
        FriendChatEntry(player(entry.name), entry.worldId, entry.rank, entry.worldName)
    }
}

internal fun OldSchoolAliases.friendChatSingleUser(
    message: UpdateFriendChatChannelSingleUser,
): UpdateFriendChatChannelSingleUser {
    return UpdateFriendChatChannelSingleUser(
        when (val user = message.user) {
            is UpdateFriendChatChannelSingleUser.AddedFriendChatUser -> {
                UpdateFriendChatChannelSingleUser.AddedFriendChatUser(
                    player(user.name),
                    user.worldId,
                    user.rank,
                    user.worldName,
                )
            }
            is UpdateFriendChatChannelSingleUser.RemovedFriendChatUser -> {
                UpdateFriendChatChannelSingleUser.RemovedFriendChatUser(player(user.name), user.worldId)
            }
        },
    )
}

internal fun OldSchoolAliases.tradingPost(message: UpdateTradingPost): UpdateTradingPost {
    val update = message.updateType as? UpdateTradingPost.SetTradingPostOfferList ?: return message
    val offers =
        update.offers.map { offer ->
            UpdateTradingPost.TradingPostOffer(
                player(offer.name),
                player(offer.previousName),
                offer.world,
                offer.time,
                offer.price,
                offer.count,
            )
        }
    return UpdateTradingPost(
        UpdateTradingPost.SetTradingPostOfferList(update.age, update.obj, update.status, offers),
    )
}

internal fun OldSchoolAliases.tradingPost(message: UpdateTradingPostV2): UpdateTradingPostV2 {
    val update = message.update ?: return message
    val offers =
        update.offers.map { offer ->
            offer.copy(
                name = player(offer.name),
                previousName = player(offer.previousName),
            )
        }
    return message.copy(update = update.copy(offers = offers))
}
