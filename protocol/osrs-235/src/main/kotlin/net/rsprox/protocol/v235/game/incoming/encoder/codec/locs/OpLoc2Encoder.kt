package net.rsprox.protocol.v235.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLoc
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v235.game.incoming.decoder.prot.GameClientProt

internal class OpLoc2Encoder : MessageEncoder<GameClientProt, OpLoc> {
    override val prot: GameClientProt = GameClientProt.OPLOC2

    override fun encode(
        buffer: JagByteBuf,
        message: OpLoc,
    ) {
        require(message.op == 2) { "OPLOC2 requires op 2" }
        buffer.p2Alt3(message.x)
        buffer.p2Alt3(message.z)
        buffer.p1Alt3(message.controlKey.toInt())
        buffer.p2(message.id)
    }
}
