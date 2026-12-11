package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocPrefetch

@Consistent
public class LocPrefetchEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, LocPrefetch> {
    override fun encode(
        buffer: JagByteBuf,
        message: LocPrefetch,
    ) {
        buffer.p4(message.id)
        buffer.p1(message.shape)
    }
}
