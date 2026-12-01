package net.rsprox.protocol.v226.game.outgoing.decoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateToCoordinate
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v226.game.outgoing.decoder.prot.GameServerProt

@Consistent
internal class CamRotateToCoordinateDecoder : ProxyMessageDecoder<CamRotateToCoordinate> {
    override val prot: ClientProt = GameServerProt.CAM_ROTATETO_COORDINATE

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
