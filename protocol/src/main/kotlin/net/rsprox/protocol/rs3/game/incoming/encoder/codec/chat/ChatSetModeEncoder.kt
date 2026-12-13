package net.rsprox.protocol.rs3.game.incoming.encoder.codec.chat

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.chat.ChatSetMode

@Consistent
public class ChatSetModeEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ChatSetMode> {
    override fun encode(
        buffer: JagByteBuf,
        message: ChatSetMode,
    ) {
        buffer.p1(message.channel)
        buffer.p1(message.mode)
    }
}
