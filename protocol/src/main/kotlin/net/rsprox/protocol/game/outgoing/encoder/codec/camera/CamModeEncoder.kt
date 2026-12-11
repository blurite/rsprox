package net.rsprox.protocol.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamMode

@Consistent
public class CamModeEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CamMode> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamMode,
    ) {
        buffer.p1(message.mode)
    }
}
