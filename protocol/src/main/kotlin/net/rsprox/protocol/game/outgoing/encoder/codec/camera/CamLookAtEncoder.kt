package net.rsprox.protocol.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamLookAt

@Consistent
public class CamLookAtEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CamLookAt> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamLookAt,
    ) {
        buffer.p1(message.destinationXInBuildArea)
        buffer.p1(message.destinationZInBuildArea)
        buffer.p2(message.height)
        buffer.p1(message.speed)
        buffer.p1(message.acceleration)
    }
}
