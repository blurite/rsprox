package net.rsprox.protocol.v234.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLoc
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v234.game.incoming.decoder.prot.GameClientProt

internal class OpLoc5Encoder : MessageEncoder<GameClientProt, OpLoc> {
    override val prot: GameClientProt = GameClientProt.OPLOC5

    override fun encode(
        buffer: JagByteBuf,
        message: OpLoc,
    ) {
        require(message.op == 5) { "OPLOC5 requires op 5" }
        buffer.p2Alt1(message.id)
        buffer.p2Alt3(message.z)
        buffer.p2Alt1(message.x)
        buffer.p1Alt1(message.controlKey.toInt())
    }
}
