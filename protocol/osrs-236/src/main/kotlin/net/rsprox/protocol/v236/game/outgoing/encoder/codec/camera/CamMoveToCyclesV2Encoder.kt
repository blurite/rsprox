package net.rsprox.protocol.v236.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToCyclesV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v236.game.outgoing.decoder.prot.GameServerProt

internal class CamMoveToCyclesV2Encoder : MessageEncoder<GameServerProt, CamMoveToCyclesV2> {
    override val prot: GameServerProt = GameServerProt.CAM_MOVETO_CYCLES_V2

    override fun encode(
        buffer: JagByteBuf,
        message: CamMoveToCyclesV2,
    ) {
        buffer.p2Alt1(message.x)
        buffer.p1(message.ignoreTerrain.toInt())
        buffer.p1(message.easing.id)
        buffer.p2Alt1(message.cycles)
        buffer.p2Alt3(message.z)
        buffer.p2Alt2(message.height)
    }
}
