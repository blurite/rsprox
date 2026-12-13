package net.rsprox.protocol.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.social.UpdateFriendList
import net.rsprox.protocol.toInt

@Consistent
public class UpdateFriendListEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateFriendList> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateFriendList,
    ) {
        for (friend in message.friends) {
            buffer.p1(friend.added.toInt())
            buffer.pjstr(friend.name)
            buffer.pjstr(friend.previousName.orEmpty())
            buffer.p2(friend.worldId)
            buffer.p1(friend.rank)
            buffer.p1(friend.properties)
            if (friend is UpdateFriendList.OnlineFriend) {
                buffer.pjstr(friend.worldName)
                buffer.p1(friend.platform)
                buffer.p4(friend.worldFlags)
            }
            buffer.pjstr(friend.notes)
        }
    }
}
