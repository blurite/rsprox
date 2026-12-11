package net.rsprox.protocol.game.incoming.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.social.IgnoreListDel

@Consistent
public class IgnoreListDelEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, IgnoreListDel> {
    override fun encode(
        buffer: JagByteBuf,
        message: IgnoreListDel,
    ) {
        buffer.pjstr(message.name)
    }
}
