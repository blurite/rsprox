package net.rsprox.protocol.v238.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToArcV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt

internal class CamMoveToArcV2Encoder : MessageEncoder<GameServerProt, CamMoveToArcV2> {
    override val prot: GameServerProt = GameServerProt.CAM_MOVETO_ARC_V2

    override fun encode(
        buffer: JagByteBuf,
        message: CamMoveToArcV2,
    ) {
        buffer.p1(message.ignoreTerrain.toInt())
        buffer.p2Alt2(message.destinationZ)
        buffer.p2Alt2(message.cycles)
        buffer.p2Alt1(message.height)
        buffer.p2Alt1(message.centerX)
        buffer.p2Alt1(message.destinationX)
        buffer.p2Alt2(message.centerZ)
        buffer.p1Alt3(message.easing.id)
    }
}
