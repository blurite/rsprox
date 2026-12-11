package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePlayerGroup

@Consistent
public class MessagePlayerGroupEncoder<P : ServerProt>(
    override val prot: P,
    private val huffmanCodec: HuffmanCodec,
) : MessageEncoder<P, MessagePlayerGroup> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessagePlayerGroup,
    ) {
        buffer.pStringCp1252(message.sender)
        buffer.p2(message.messageWorld)
        buffer.p3(message.messageCounter)
        buffer.p1(message.chatCrown)
        buffer.p1(message.broadcast)
        huffmanCodec.encode(buffer, message.message)
    }
}
