package net.rsprox.protocol.game.outgoing.encoder.codec.friendchat

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.friendchat.MessageFriendChannel

@Consistent
public class MessageFriendChannelEncoder<P : ServerProt>(
    override val prot: P,
    private val huffmanCodec: HuffmanCodec,
) : MessageEncoder<P, MessageFriendChannel> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessageFriendChannel,
    ) {
        buffer.pjstr(message.sender)
        buffer.p8(encodeChannelName(message.channelName))
        buffer.p2(message.worldId)
        buffer.p3(message.worldMessageCounter)
        buffer.p1(message.chatCrownType)
        huffmanCodec.encode(buffer, message.message)
    }
}
