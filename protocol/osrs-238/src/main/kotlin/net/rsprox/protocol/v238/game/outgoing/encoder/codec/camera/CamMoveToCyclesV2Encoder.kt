package net.rsprox.protocol.v238.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToCyclesV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt

internal class CamMoveToCyclesV2Encoder : MessageEncoder<GameServerProt, CamMoveToCyclesV2> {
    override val prot: GameServerProt = GameServerProt.CAM_MOVETO_CYCLES_V2

    override fun encode(
        buffer: JagByteBuf,
        message: CamMoveToCyclesV2,
    ) {
        buffer.p1Alt2(message.easing.id)
        buffer.p2Alt2(message.z)
        buffer.p2(message.x)
        buffer.p1Alt3(message.ignoreTerrain.toInt())
        buffer.p2Alt2(message.height)
        buffer.p2Alt3(message.cycles)
    }
}
