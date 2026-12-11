package net.rsprox.protocol.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.UrlOpen

@Consistent
public class UrlOpenEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UrlOpen> {
    override fun encode(
        buffer: JagByteBuf,
        message: UrlOpen,
    ) {
        buffer.pjstr(message.url)
    }
}
