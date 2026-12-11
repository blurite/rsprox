package net.rsprox.protocol.v240.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToV2
import net.rsprox.protocol.v240.game.outgoing.decoder.prot.GameServerProt

internal class CamMoveToV2Encoder : MessageEncoder<GameServerProt, CamMoveToV2> {
    override val prot: GameServerProt = GameServerProt.CAM_MOVETO_V2

    override fun encode(
        buffer: JagByteBuf,
        message: CamMoveToV2,
    ) {
        buffer.p2(message.z)
        buffer.p1Alt1(message.rate2)
        buffer.p2(message.height)
        buffer.p2Alt3(message.x)
        buffer.p1Alt3(message.rate)
    }
}
