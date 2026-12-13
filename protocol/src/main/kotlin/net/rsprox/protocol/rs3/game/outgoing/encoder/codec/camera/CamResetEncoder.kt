package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamReset

@Consistent
public class CamResetEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CamReset> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamReset,
    ) {
        // This packet has no payload.
    }
}
