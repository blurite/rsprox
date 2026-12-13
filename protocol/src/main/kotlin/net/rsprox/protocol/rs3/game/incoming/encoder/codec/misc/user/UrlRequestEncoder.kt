package net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.UrlRequest

@Consistent
public class UrlRequestEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, UrlRequest> {
    override fun encode(
        buffer: JagByteBuf,
        message: UrlRequest,
    ) {
        buffer.pStringCp1252(message.url)
        buffer.pStringCp1252(message.target)
        buffer.pStringCp1252(message.tracking)
        buffer.p1(message.flags)
    }
}
