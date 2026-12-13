package net.rsprox.protocol.v231.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLoc
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v231.game.incoming.decoder.prot.GameClientProt

internal class OpLoc3Encoder : MessageEncoder<GameClientProt, OpLoc> {
    override val prot: GameClientProt = GameClientProt.OPLOC3

    override fun encode(
        buffer: JagByteBuf,
        message: OpLoc,
    ) {
        require(message.op == 3) { "OPLOC3 requires op 3" }
        buffer.p2Alt1(message.id)
        buffer.p2Alt3(message.z)
        buffer.p1Alt3(message.controlKey.toInt())
        buffer.p2Alt1(message.x)
    }
}
