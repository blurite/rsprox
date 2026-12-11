package net.rsprox.protocol.game.outgoing.decoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateToCoordinate
import net.rsprox.protocol.session.Session

@Consistent
public class CamRotateToCoordinateDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<CamRotateToCoordinate> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): CamRotateToCoordinate {
        val destinationXInBuildArea = buffer.g1()
        val destinationZInBuildArea = buffer.g1()
        val height = buffer.g2()
        val duration = buffer.g2()
        val function = buffer.g1()
        return CamRotateToCoordinate(
            destinationXInBuildArea,
            destinationZInBuildArea,
            height,
            duration,
            function,
        )
    }
}
