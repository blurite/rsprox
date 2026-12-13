package net.rsprox.protocol.game.outgoing.encoder.codec.friendchat

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelFull

@Consistent
public class UpdateFriendChatChannelFullEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateFriendChatChannelFull> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateFriendChatChannelFull,
    ) {
        when (val update = message.updateType) {
            is UpdateFriendChatChannelFull.JoinUpdate -> {
                buffer.pjstr(update.channelOwner)
                buffer.p8(encodeChannelName(update.channelName))
                buffer.p1(update.kickRank)
                require(update.entries.size <= Byte.MAX_VALUE.toInt()) { "Too many friends chat entries" }
                buffer.p1(update.entries.size)
                for (entry in update.entries) {
                    buffer.pjstr(entry.name)
                    buffer.p2(entry.worldId)
                    buffer.p1(entry.rank)
                    buffer.pjstr(entry.worldName)
                }
            }
            UpdateFriendChatChannelFull.LeaveUpdate -> Unit
        }
    }
}
