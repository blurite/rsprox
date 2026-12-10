package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePublic
import net.rsprox.protocol.rs3v951beta.buffer.readNativeHuffman
import net.rsprox.protocol.rs3v951beta.cache.readQuickChat
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class MessagePublicDecoder(
    private val huffmanCodec: HuffmanCodec?,
) : ProxyMessageDecoder<MessagePublic> {
    override val prot: ClientProt = GameServerProt.MESSAGE_PUBLIC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): MessagePublic {
        val playerIndex = buffer.g2()
        val colourEffectAndQuickFlag = buffer.g2()
        val chatCrown = buffer.g1()
        if (colourEffectAndQuickFlag and QUICK_CHAT_FLAG != 0) {
            val phraseId = buffer.g2()
            return MessagePublic(
                playerIndex,
                colourEffectAndQuickFlag,
                chatCrown,
                null,
                phraseId,
                buffer.readQuickChat(session, phraseId),
            )
        }
        return MessagePublic(playerIndex, colourEffectAndQuickFlag, chatCrown, buffer.readNativeHuffman(huffmanCodec))
    }

    private companion object {
        const val QUICK_CHAT_FLAG = 0x8000
    }
}
