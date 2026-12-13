package net.rsprox.protocol.rs3v950.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.MoveGameClick
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.toInt

internal class MoveGameClickEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, MoveGameClick> {
    override fun encode(
        buffer: JagByteBuf,
        message: MoveGameClick,
    ) {
        buffer.p2(message.z)
        buffer.p1Alt1(message.controlKey.toInt())
        buffer.p2Alt3(message.x)
    }
}
