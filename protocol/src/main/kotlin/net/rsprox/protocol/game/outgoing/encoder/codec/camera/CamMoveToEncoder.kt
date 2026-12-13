package net.rsprox.protocol.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveTo

@Consistent
public class CamMoveToEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CamMoveTo> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamMoveTo,
    ) {
        buffer.p1(message.destinationXInBuildArea)
        buffer.p1(message.destinationZInBuildArea)
        buffer.p2(message.height)
        buffer.p1(message.speed)
        buffer.p1(message.acceleration)
    }
}
