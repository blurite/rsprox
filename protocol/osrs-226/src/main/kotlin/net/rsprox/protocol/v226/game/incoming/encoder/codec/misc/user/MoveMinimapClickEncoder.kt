package net.rsprox.protocol.v226.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.MoveMinimapClick
import net.rsprox.protocol.v226.game.incoming.decoder.prot.GameClientProt

internal class MoveMinimapClickEncoder : MessageEncoder<GameClientProt, MoveMinimapClick> {
    override val prot: GameClientProt = GameClientProt.MOVE_MINIMAPCLICK

    override fun encode(
        buffer: JagByteBuf,
        message: MoveMinimapClick,
    ) {
        buffer.p1Alt1(message.keyCombination)
        buffer.p2Alt3(message.x)
        buffer.p2Alt2(message.z)
        buffer.p1(message.minimapWidth)
        buffer.p1(message.minimapHeight)
        buffer.p2(message.cameraAngleY)
        buffer.p1(57)
        buffer.p1(0)
        buffer.p1(0)
        buffer.p1(89)
        buffer.p2(message.fineX)
        buffer.p2(message.fineZ)
        buffer.p1(63)
    }
}
