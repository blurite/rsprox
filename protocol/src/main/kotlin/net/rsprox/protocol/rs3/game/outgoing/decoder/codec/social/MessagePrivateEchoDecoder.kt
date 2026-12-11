package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.buffer.gHuffmanString
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePrivateEcho
import net.rsprox.protocol.session.Session

@Consistent
public class MessagePrivateEchoDecoder(
    override val prot: ClientProt,
    private val huffmanCodec: HuffmanCodec?,
) : ProxyMessageDecoder<MessagePrivateEcho> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): MessagePrivateEcho {
        val recipient = buffer.gStringCp1252()
        val message = buffer.gHuffmanString(huffmanCodec)
        return MessagePrivateEcho(
            recipient,
            message,
        )
    }
}
