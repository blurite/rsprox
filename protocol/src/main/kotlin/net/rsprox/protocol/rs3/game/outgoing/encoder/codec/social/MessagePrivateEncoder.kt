package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePrivate

@Consistent
public class MessagePrivateEncoder<P : ServerProt>(
    override val prot: P,
    private val huffmanCodec: HuffmanCodec,
) : MessageEncoder<P, MessagePrivate> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessagePrivate,
    ) {
        buffer.p1(message.baseNameFlag)
        buffer.pStringCp1252(message.sender)
        if (message.baseNameFlag == 1) {
            buffer.pStringCp1252(requireNotNull(message.baseName))
        }
        buffer.p2(message.messageWorld)
        buffer.p3(message.messageCounter)
        buffer.p1(message.chatCrown)
        huffmanCodec.encode(buffer, message.message)
    }
}
