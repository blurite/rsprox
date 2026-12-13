package net.rsprox.protocol.rs3.game.incoming.encoder.codec.chat

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.chat.SetChatFilterSettings

@Consistent
public class SetChatFilterSettingsEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, SetChatFilterSettings> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetChatFilterSettings,
    ) {
        buffer.p1(message.publicMode)
        buffer.p1(message.privateMode)
        buffer.p1(message.tradeMode)
    }
}
