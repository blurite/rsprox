package net.rsprox.protocol.game.outgoing.encoder.codec.friendchat

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelSingleUser

@Consistent
public class UpdateFriendChatChannelSingleUserEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateFriendChatChannelSingleUser> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateFriendChatChannelSingleUser,
    ) {
        val user = message.user
        buffer.pjstr(user.name)
        buffer.p2(user.worldId)
        buffer.p1(user.rank)
        if (user is UpdateFriendChatChannelSingleUser.AddedFriendChatUser) buffer.pjstr(user.worldName)
    }
}
