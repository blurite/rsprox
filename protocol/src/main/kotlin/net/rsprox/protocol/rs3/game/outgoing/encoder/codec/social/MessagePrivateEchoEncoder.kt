package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePrivateEcho

@Consistent
public class MessagePrivateEchoEncoder<P : ServerProt>(
    override val prot: P,
    private val huffmanCodec: HuffmanCodec,
) : MessageEncoder<P, MessagePrivateEcho> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessagePrivateEcho,
    ) {
        buffer.pStringCp1252(message.recipient)
        huffmanCodec.encode(buffer, message.message)
    }
}
