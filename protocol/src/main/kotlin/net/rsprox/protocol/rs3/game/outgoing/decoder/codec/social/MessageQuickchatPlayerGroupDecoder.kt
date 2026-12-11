package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.cache.readQuickChat
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatPlayerGroup
import net.rsprox.protocol.session.Session

@Consistent
public class MessageQuickchatPlayerGroupDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<MessageQuickchatPlayerGroup> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): MessageQuickchatPlayerGroup {
        val sender = buffer.gStringCp1252()
        val messageWorld = buffer.g2()
        val messageCounter = buffer.g3()
        val chatCrown = buffer.g1()
        val broadcast = buffer.g1()
        val phraseId = buffer.g2()
        return MessageQuickchatPlayerGroup(
            sender,
            messageWorld,
            messageCounter,
            chatCrown,
            broadcast,
            phraseId,
            buffer.readQuickChat(session, phraseId),
        )
    }
}
