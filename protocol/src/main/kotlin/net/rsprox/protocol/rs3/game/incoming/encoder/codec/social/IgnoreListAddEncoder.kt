package net.rsprox.protocol.rs3.game.incoming.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.social.IgnoreListAdd

@Consistent
public class IgnoreListAddEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, IgnoreListAdd> {
    override fun encode(
        buffer: JagByteBuf,
        message: IgnoreListAdd,
    ) {
        buffer.pStringCp1252(message.name)
        buffer.p1(message.temporary)
    }
}
