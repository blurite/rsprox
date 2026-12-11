package net.rsprox.protocol.v243.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateBy
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt

internal class CamRotateByEncoder : MessageEncoder<GameServerProt, CamRotateBy> {
    override val prot: GameServerProt = GameServerProt.CAM_ROTATEBY

    override fun encode(
        buffer: JagByteBuf,
        message: CamRotateBy,
    ) {
        buffer.p2(message.yAngle)
        buffer.p2(message.xAngle)
        buffer.p2(message.duration)
        buffer.p1(message.function.id)
    }
}
