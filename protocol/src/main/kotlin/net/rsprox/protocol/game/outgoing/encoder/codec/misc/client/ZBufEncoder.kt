package net.rsprox.protocol.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.ZBuf

@Consistent
public class ZBufEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ZBuf> {
    override fun encode(
        buffer: JagByteBuf,
        message: ZBuf,
    ) {
        buffer.pboolean(message.enabled)
    }
}
