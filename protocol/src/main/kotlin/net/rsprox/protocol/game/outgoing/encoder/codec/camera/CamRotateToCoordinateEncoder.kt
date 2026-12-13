package net.rsprox.protocol.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateToCoordinate

@Consistent
public class CamRotateToCoordinateEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CamRotateToCoordinate> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamRotateToCoordinate,
    ) {
        buffer.p1(message.destinationXInBuildArea)
        buffer.p1(message.destinationZInBuildArea)
        buffer.p2(message.height)
        buffer.p2(message.duration)
        buffer.p1(message.function.id)
    }
}
