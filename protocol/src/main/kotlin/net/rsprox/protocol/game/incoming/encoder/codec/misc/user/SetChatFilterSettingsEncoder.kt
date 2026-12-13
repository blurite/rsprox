package net.rsprox.protocol.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.SetChatFilterSettings

@Consistent
public class SetChatFilterSettingsEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, SetChatFilterSettings> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetChatFilterSettings,
    ) {
        buffer.p1(message.publicChatFilter)
        buffer.p1(message.privateChatFilter)
        buffer.p1(message.tradeChatFilter)
    }
}
