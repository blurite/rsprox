package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamSmoothReset

@Consistent
public class CamSmoothResetEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CamSmoothReset> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamSmoothReset,
    ) {
        // This packet has no payload.
    }
}
