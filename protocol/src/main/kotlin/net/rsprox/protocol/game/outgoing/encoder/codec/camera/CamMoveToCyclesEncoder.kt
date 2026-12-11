package net.rsprox.protocol.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToCycles

@Consistent
public class CamMoveToCyclesEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CamMoveToCycles> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamMoveToCycles,
    ) {
        buffer.p1(message.destinationXInBuildArea)
        buffer.p1(message.destinationZInBuildArea)
        buffer.p2(message.height)
        buffer.p2(message.duration)
        buffer.pboolean(message.ignoreTerrain)
        buffer.p1(message.function.id)
    }
}
