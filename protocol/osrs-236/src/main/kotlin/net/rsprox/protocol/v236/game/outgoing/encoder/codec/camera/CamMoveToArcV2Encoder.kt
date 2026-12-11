package net.rsprox.protocol.v236.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToArcV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v236.game.outgoing.decoder.prot.GameServerProt

internal class CamMoveToArcV2Encoder : MessageEncoder<GameServerProt, CamMoveToArcV2> {
    override val prot: GameServerProt = GameServerProt.CAM_MOVETO_ARC_V2

    override fun encode(
        buffer: JagByteBuf,
        message: CamMoveToArcV2,
    ) {
        buffer.p1Alt1(message.ignoreTerrain.toInt())
        buffer.p1(message.easing.id)
        buffer.p2(message.height)
        buffer.p2Alt3(message.centerZ)
        buffer.p2(message.destinationZ)
        buffer.p2Alt1(message.cycles)
        buffer.p2Alt2(message.centerX)
        buffer.p2(message.destinationX)
    }
}
