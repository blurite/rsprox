package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.cache.writeServerQuickChat
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatPrivateEcho

@Consistent
public class MessageQuickchatPrivateEchoEncoder<P : ServerProt>(
    override val prot: P,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<P, MessageQuickchatPrivateEcho> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessageQuickchatPrivateEcho,
    ) {
        buffer.pStringCp1252(message.recipient)
        buffer.writeServerQuickChat(requireNotNull(definitions), message.phraseId, message.quickChat)
    }
}
