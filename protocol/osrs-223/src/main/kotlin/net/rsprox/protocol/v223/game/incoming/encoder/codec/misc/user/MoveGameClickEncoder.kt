package net.rsprox.protocol.v223.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.MoveGameClick
import net.rsprox.protocol.v223.game.incoming.decoder.prot.GameClientProt

internal class MoveGameClickEncoder : MessageEncoder<GameClientProt, MoveGameClick> {
    override val prot: GameClientProt = GameClientProt.MOVE_GAMECLICK

    override fun encode(
        buffer: JagByteBuf,
        message: MoveGameClick,
    ) {
        buffer.p2Alt1(message.z)
        buffer.p1(message.keyCombination)
        buffer.p2Alt2(message.x)
    }
}
