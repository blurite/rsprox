package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varc.ResetClientVarcache

@Consistent
public class ResetClientVarcacheEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ResetClientVarcache> {
    override fun encode(
        buffer: JagByteBuf,
        message: ResetClientVarcache,
    ) {
        // This packet has no payload.
    }
}
