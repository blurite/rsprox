package net.rsprox.protocol.v238.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateToCoordinateV2
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt

internal class CamRotateToCoordinateV2Encoder : MessageEncoder<GameServerProt, CamRotateToCoordinateV2> {
    override val prot: GameServerProt = GameServerProt.CAM_ROTATETO_COORDINATE_V2

    override fun encode(
        buffer: JagByteBuf,
        message: CamRotateToCoordinateV2,
    ) {
        buffer.p2Alt3(message.height)
        buffer.p2(message.x)
        buffer.p1Alt1(message.easing.id)
        buffer.p2Alt3(message.z)
        buffer.p2Alt2(message.cycles)
    }
}
