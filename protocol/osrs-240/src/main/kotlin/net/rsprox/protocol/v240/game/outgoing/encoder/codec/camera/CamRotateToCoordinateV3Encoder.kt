package net.rsprox.protocol.v240.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateToCoordinateV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v240.game.outgoing.decoder.prot.GameServerProt

internal class CamRotateToCoordinateV3Encoder : MessageEncoder<GameServerProt, CamRotateToCoordinateV3> {
    override val prot: GameServerProt = GameServerProt.CAM_ROTATETO_COORDINATE_V3

    override fun encode(
        buffer: JagByteBuf,
        message: CamRotateToCoordinateV3,
    ) {
        buffer.p2Alt2(message.height)
        buffer.p2Alt2(message.x)
        buffer.p1(message.easing.id)
        buffer.p2(message.cycles)
        buffer.p1(message.heightRelative.toInt())
        buffer.p2Alt3(message.z)
        buffer.p1(message.trackTarget.toInt())
    }
}
