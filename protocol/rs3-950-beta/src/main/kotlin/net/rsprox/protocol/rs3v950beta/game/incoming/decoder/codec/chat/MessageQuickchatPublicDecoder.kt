package net.rsprox.protocol.rs3v950beta.game.incoming.decoder.codec.chat

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.chat.MessageQuickchatPublic
import net.rsprox.protocol.rs3v950beta.cache.readQuickChat
import net.rsprox.protocol.session.Session

@Consistent
internal class MessageQuickchatPublicDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<MessageQuickchatPublic> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): MessageQuickchatPublic {
        val phraseId = buffer.g2()
        return MessageQuickchatPublic(phraseId, buffer.readQuickChat(session, phraseId, fromClient = true))
    }
}
