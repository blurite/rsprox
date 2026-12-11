package net.rsprox.protocol.rs3.game.incoming.encoder.codec.chat

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.cache.writeClientQuickChat
import net.rsprox.protocol.rs3.game.incoming.model.chat.MessageQuickchatPrivate

@Consistent
public class MessageQuickchatPrivateEncoder<P : ClientProt>(
    override val prot: P,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<P, MessageQuickchatPrivate> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessageQuickchatPrivate,
    ) {
        val cache = checkNotNull(definitions) { "RS3 packet cache is not initialized" }
        buffer.pStringCp1252(message.recipient)
        buffer.writeClientQuickChat(cache, message.phraseId, message.quickChat)
    }
}
