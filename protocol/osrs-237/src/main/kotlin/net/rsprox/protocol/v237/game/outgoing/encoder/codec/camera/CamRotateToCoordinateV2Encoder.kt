package net.rsprox.protocol.v237.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateToCoordinateV2
import net.rsprox.protocol.v237.game.outgoing.decoder.prot.GameServerProt

internal class CamRotateToCoordinateV2Encoder : MessageEncoder<GameServerProt, CamRotateToCoordinateV2> {
    override val prot: GameServerProt = GameServerProt.CAM_ROTATETO_COORDINATE_V2

    override fun encode(
        buffer: JagByteBuf,
        message: CamRotateToCoordinateV2,
    ) {
        buffer.p2Alt1(message.height)
        buffer.p2Alt1(message.z)
        buffer.p1(message.easing.id)
        buffer.p2(message.x)
        buffer.p2(message.cycles)
    }
}
