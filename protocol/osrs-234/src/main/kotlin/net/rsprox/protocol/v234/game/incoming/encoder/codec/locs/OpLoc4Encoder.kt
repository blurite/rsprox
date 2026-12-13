package net.rsprox.protocol.v234.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLoc
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v234.game.incoming.decoder.prot.GameClientProt

internal class OpLoc4Encoder : MessageEncoder<GameClientProt, OpLoc> {
    override val prot: GameClientProt = GameClientProt.OPLOC4

    override fun encode(
        buffer: JagByteBuf,
        message: OpLoc,
    ) {
        require(message.op == 4) { "OPLOC4 requires op 4" }
        buffer.p2Alt2(message.id)
        buffer.p1Alt3(message.controlKey.toInt())
        buffer.p2Alt1(message.x)
        buffer.p2Alt1(message.z)
    }
}
