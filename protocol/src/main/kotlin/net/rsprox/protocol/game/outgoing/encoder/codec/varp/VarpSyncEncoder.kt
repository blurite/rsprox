package net.rsprox.protocol.game.outgoing.encoder.codec.varp

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.varp.VarpSync

@Consistent
public class VarpSyncEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, VarpSync> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarpSync,
    ) {
    }
}
