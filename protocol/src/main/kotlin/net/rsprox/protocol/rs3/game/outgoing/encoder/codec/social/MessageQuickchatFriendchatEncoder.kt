package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.cache.writeServerQuickChat
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatFriendchat

@Consistent
public class MessageQuickchatFriendchatEncoder<P : ServerProt>(
    override val prot: P,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<P, MessageQuickchatFriendchat> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessageQuickchatFriendchat,
    ) {
        buffer.p1(message.baseNameFlag)
        buffer.pStringCp1252(message.sender)
        if (message.baseNameFlag == 1) {
            buffer.pStringCp1252(requireNotNull(message.baseName))
        }
        buffer.pStringCp1252(message.channelName)
        buffer.p2(message.messageWorld)
        buffer.p3(message.messageCounter)
        buffer.p1(message.chatCrown)
        buffer.writeServerQuickChat(requireNotNull(definitions), message.phraseId, message.quickChat)
    }
}
