package net.rsprox.protocol.v236.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLoc
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v236.game.incoming.decoder.prot.GameClientProt

internal class OpLoc1Encoder : MessageEncoder<GameClientProt, OpLoc> {
    override val prot: GameClientProt = GameClientProt.OPLOC1

    override fun encode(
        buffer: JagByteBuf,
        message: OpLoc,
    ) {
        require(message.op == 1) { "OPLOC1 requires op 1" }
        buffer.p1Alt1(message.controlKey.toInt())
        buffer.p2Alt3(message.z)
        buffer.p2(message.id)
        buffer.p2Alt2(message.x)
    }
}
