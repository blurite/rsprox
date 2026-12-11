package net.rsprox.protocol.game.outgoing.encoder.codec.friendchat

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelFullV2

@Consistent
public class UpdateFriendChatChannelFullV2Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateFriendChatChannelFullV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateFriendChatChannelFullV2,
    ) {
        when (val update = message.updateType) {
            is UpdateFriendChatChannelFullV2.JoinUpdate -> {
                buffer.pjstr(update.channelOwner)
                buffer.p8(encodeChannelName(update.channelName))
                buffer.p1(update.kickRank)
                buffer.pSmart1or2null(update.entries.size)
                for (entry in update.entries) {
                    buffer.pjstr(entry.name)
                    buffer.p2(entry.worldId)
                    buffer.p1(entry.rank)
                    buffer.pjstr(entry.worldName)
                }
            }
            UpdateFriendChatChannelFullV2.LeaveUpdate -> Unit
        }
    }
}
