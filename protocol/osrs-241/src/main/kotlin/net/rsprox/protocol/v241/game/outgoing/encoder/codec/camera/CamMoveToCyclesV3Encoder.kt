package net.rsprox.protocol.v241.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToCyclesV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v241.game.outgoing.decoder.prot.GameServerProt

internal class CamMoveToCyclesV3Encoder : MessageEncoder<GameServerProt, CamMoveToCyclesV3> {
    override val prot: GameServerProt = GameServerProt.CAM_MOVETO_CYCLES_V3

    override fun encode(
        buffer: JagByteBuf,
        message: CamMoveToCyclesV3,
    ) {
        buffer.p2Alt3(message.height)
        buffer.p1Alt3(message.ignoreTerrain.toInt())
        buffer.p1Alt1(message.heightRelative.toInt())
        buffer.p2(message.x)
        buffer.p2Alt1(message.z)
        buffer.p2Alt1(message.cycles)
        buffer.p1Alt1(message.easing.id)
    }
}
