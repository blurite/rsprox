package net.rsprox.protocol.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.social.MessagePrivate

@Consistent
public class MessagePrivateEncoder<P : ServerProt>(
    override val prot: P,
    private val huffmanCodec: HuffmanCodec,
) : MessageEncoder<P, MessagePrivate> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessagePrivate,
    ) {
        buffer.pjstr(message.sender)
        buffer.p2(message.worldId)
        buffer.p3(message.worldMessageCounter)
        buffer.p1(message.chatCrownType)
        huffmanCodec.encode(buffer, message.message)
    }
}
