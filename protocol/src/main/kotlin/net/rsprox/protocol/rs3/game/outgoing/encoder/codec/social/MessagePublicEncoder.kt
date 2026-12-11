package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.cache.writeServerQuickChat
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePublic

@Consistent
public class MessagePublicEncoder<P : ServerProt>(
    override val prot: P,
    private val huffmanCodec: HuffmanCodec,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<P, MessagePublic> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessagePublic,
    ) {
        buffer.p2(message.playerIndex)
        buffer.p2(message.colourEffectAndQuickFlag)
        buffer.p1(message.chatCrown)
        if (message.colourEffectAndQuickFlag and QUICK_CHAT_FLAG != 0) {
            buffer.writeServerQuickChat(
                requireNotNull(definitions),
                requireNotNull(message.phraseId),
                requireNotNull(message.quickChat),
            )
        } else {
            huffmanCodec.encode(buffer, requireNotNull(message.message))
        }
    }

    private companion object {
        const val QUICK_CHAT_FLAG = 0x8000
    }
}
