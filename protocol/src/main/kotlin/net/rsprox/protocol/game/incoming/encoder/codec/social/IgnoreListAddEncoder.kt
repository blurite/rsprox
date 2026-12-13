package net.rsprox.protocol.game.incoming.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.social.IgnoreListAdd

@Consistent
public class IgnoreListAddEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, IgnoreListAdd> {
    override fun encode(
        buffer: JagByteBuf,
        message: IgnoreListAdd,
    ) {
        buffer.pjstr(message.name)
    }
}
