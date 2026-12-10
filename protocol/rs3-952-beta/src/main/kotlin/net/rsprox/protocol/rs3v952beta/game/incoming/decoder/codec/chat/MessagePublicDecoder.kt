package net.rsprox.protocol.rs3v952beta.game.incoming.decoder.codec.chat

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.chat.MessagePublic
import net.rsprox.protocol.rs3v952beta.buffer.readNativeHuffman
import net.rsprox.protocol.session.Session

@Consistent
internal class MessagePublicDecoder(
    override val prot: ClientProt,
    private val huffmanCodec: HuffmanCodec,
) : ProxyMessageDecoder<MessagePublic> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): MessagePublic {
        val colour = buffer.g1()
        val effect = buffer.g1()
        val message = buffer.readNativeHuffman(huffmanCodec)
        return MessagePublic(
            colour = colour,
            effect = effect,
            message = message,
        )
    }
}
