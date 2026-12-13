package net.rsprox.protocol.v238.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToV2
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt

internal class CamMoveToV2Encoder : MessageEncoder<GameServerProt, CamMoveToV2> {
    override val prot: GameServerProt = GameServerProt.CAM_MOVETO_V2

    override fun encode(
        buffer: JagByteBuf,
        message: CamMoveToV2,
    ) {
        buffer.p2Alt1(message.z)
        buffer.p2Alt3(message.x)
        buffer.p1Alt2(message.rate2)
        buffer.p1(message.rate)
        buffer.p2Alt2(message.height)
    }
}
