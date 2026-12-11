package net.rsprox.protocol.rs3.game.incoming.encoder.codec.chat

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.chat.MessagePublic

@Consistent
public class MessagePublicEncoder<P : ClientProt>(
    override val prot: P,
    private val huffmanCodec: HuffmanCodec,
) : MessageEncoder<P, MessagePublic> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessagePublic,
    ) {
        buffer.p1(message.colour)
        buffer.p1(message.effect)
        huffmanCodec.encode(buffer, message.message)
    }
}
