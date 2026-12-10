package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatPrivate
import net.rsprox.protocol.rs3v951beta.cache.readQuickChat
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class MessageQuickchatPrivateDecoder : ProxyMessageDecoder<MessageQuickchatPrivate> {
    override val prot: ClientProt = GameServerProt.MESSAGE_QUICKCHAT_PRIVATE

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): MessageQuickchatPrivate {
        val baseNameFlag = buffer.g1()
        val sender = buffer.gStringCp1252()
        val baseName = if (baseNameFlag == 1) buffer.gStringCp1252() else null
        val messageWorld = buffer.g2()
        val messageCounter = buffer.g3()
        val chatCrown = buffer.g1()
        val phraseId = buffer.g2()
        return MessageQuickchatPrivate(
            baseNameFlag,
            sender,
            baseName,
            messageWorld,
            messageCounter,
            chatCrown,
            phraseId,
            buffer.readQuickChat(session, phraseId),
        )
    }
}
