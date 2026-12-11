package net.rsprox.protocol.rs3.game.incoming.encoder.codec.chat

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.chat.MessagePrivate

@Consistent
public class MessagePrivateEncoder<P : ClientProt>(
    override val prot: P,
    private val huffmanCodec: HuffmanCodec,
) : MessageEncoder<P, MessagePrivate> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessagePrivate,
    ) {
        buffer.pStringCp1252(message.recipient)
        huffmanCodec.encode(buffer, message.message)
    }
}
