package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.ChatFilterSettingsPrivateChat

@Consistent
public class ChatFilterSettingsPrivateChatEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ChatFilterSettingsPrivateChat> {
    override fun encode(
        buffer: JagByteBuf,
        message: ChatFilterSettingsPrivateChat,
    ) {
        buffer.p1(message.privateChatFilter)
    }
}
