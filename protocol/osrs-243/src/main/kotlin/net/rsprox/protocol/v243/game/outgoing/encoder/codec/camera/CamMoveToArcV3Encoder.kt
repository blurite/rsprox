package net.rsprox.protocol.v243.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToArcV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt

internal class CamMoveToArcV3Encoder : MessageEncoder<GameServerProt, CamMoveToArcV3> {
    override val prot: GameServerProt = GameServerProt.CAM_MOVETO_ARC_V3

    override fun encode(
        buffer: JagByteBuf,
        message: CamMoveToArcV3,
    ) {
        buffer.p2Alt3(message.cycles)
        buffer.p2(message.height)
        buffer.p2(message.centerZ)
        buffer.p1Alt3(message.heightRelative.toInt())
        buffer.p2(message.centerX)
        buffer.p1(message.easing.id)
        buffer.p2Alt3(message.destinationX)
        buffer.p2Alt3(message.destinationZ)
        buffer.p1Alt1(message.ignoreTerrain.toInt())
    }
}
