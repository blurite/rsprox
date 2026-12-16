package net.rsprox.scrubber

import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendchatChannelFull
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendlist
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateIgnorelist

internal fun RecordingAliases.runeScapeFriends(message: UpdateFriendlist): UpdateFriendlist {
    return message.copy(
        friends =
            message.friends.map { friend ->
                friend.copy(name = player(friend.name), previousName = player(friend.previousName), note = "")
            },
    )
}

internal fun RecordingAliases.runeScapeIgnores(message: UpdateIgnorelist): UpdateIgnorelist {
    return message.copy(
        ignores =
            message.ignores.map { ignored ->
                ignored.copy(name = player(ignored.name), previousName = player(ignored.previousName), note = "")
            },
    )
}

internal fun RecordingAliases.runeScapeFriendChat(message: UpdateFriendchatChannelFull): UpdateFriendchatChannelFull {
    val channel = message.channel ?: return message
    return message.copy(
        channel =
            channel.copy(
                owner = player(channel.owner),
                alias = channel.alias?.let(::player),
                name = friendChat(channel.name),
                members =
                    channel.members?.map { member ->
                        member.copy(name = player(member.name), alias = member.alias?.let(::player))
                    },
            ),
    )
}
