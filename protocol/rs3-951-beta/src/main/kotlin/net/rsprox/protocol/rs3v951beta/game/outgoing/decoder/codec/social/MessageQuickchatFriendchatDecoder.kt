package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatFriendchat
import net.rsprox.protocol.rs3v951beta.buffer.readNativeString
import net.rsprox.protocol.rs3v951beta.cache.readQuickChat
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class MessageQuickchatFriendchatDecoder : ProxyMessageDecoder<MessageQuickchatFriendchat> {
    override val prot: ClientProt = GameServerProt.MESSAGE_QUICKCHAT_FRIENDCHAT

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): MessageQuickchatFriendchat {
        val alternateSenderFlag = buffer.g1()
        val sender = buffer.readNativeString()
        val alternateSender = if (alternateSenderFlag == 1) buffer.readNativeString() else null
        val channelName = buffer.readNativeString()
        val messageWorld = buffer.g2()
        val messageCounter = buffer.g3()
        val playerType = buffer.g1()
        val phraseId = buffer.g2()
        return MessageQuickchatFriendchat(
            alternateSenderFlag,
            sender,
            alternateSender,
            channelName,
            messageWorld,
            messageCounter,
            playerType,
            phraseId,
            buffer.readQuickChat(session, phraseId),
        )
    }
}
