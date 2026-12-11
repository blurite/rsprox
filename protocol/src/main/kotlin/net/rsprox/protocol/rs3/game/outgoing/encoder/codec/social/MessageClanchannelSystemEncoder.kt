package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageClanchannelSystem

@Consistent
public class MessageClanchannelSystemEncoder<P : ServerProt>(
    override val prot: P,
    private val huffmanCodec: HuffmanCodec,
) : MessageEncoder<P, MessageClanchannelSystem> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessageClanchannelSystem,
    ) {
        buffer.p1(message.channel)
        buffer.p2(message.messageWorld)
        buffer.p3(message.messageCounter)
        huffmanCodec.encode(buffer, message.message)
    }
}
