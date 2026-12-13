package net.rsprox.protocol.v242.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt

internal class CamMoveToV3Encoder : MessageEncoder<GameServerProt, CamMoveToV3> {
    override val prot: GameServerProt = GameServerProt.CAM_MOVETO_V3

    override fun encode(
        buffer: JagByteBuf,
        message: CamMoveToV3,
    ) {
        buffer.p2Alt1(message.height)
        buffer.p2Alt1(message.z)
        buffer.p1Alt2(message.rate2)
        buffer.p1Alt1(message.heightRelative.toInt())
        buffer.p2Alt3(message.x)
        buffer.p1Alt3(message.rate)
    }
}
