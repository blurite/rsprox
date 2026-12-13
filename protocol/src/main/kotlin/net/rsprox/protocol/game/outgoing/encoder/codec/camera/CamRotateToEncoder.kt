package net.rsprox.protocol.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateTo

@Consistent
public class CamRotateToEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CamRotateTo> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamRotateTo,
    ) {
        buffer.p2(message.yAngle)
        buffer.p2(message.xAngle)
        buffer.p2(message.duration)
        buffer.p1(message.function.id)
    }
}
