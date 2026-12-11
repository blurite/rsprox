package net.rsprox.protocol.game.incoming.encoder.codec.messaging

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.messaging.MessagePrivate

@Consistent
public class MessagePrivateEncoder<P : ClientProt>(
    override val prot: P,
    private val huffmanCodec: HuffmanCodec,
) : MessageEncoder<P, MessagePrivate> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessagePrivate,
    ) {
        buffer.pjstr(message.name)
        huffmanCodec.encode(buffer, message.message)
    }
}
