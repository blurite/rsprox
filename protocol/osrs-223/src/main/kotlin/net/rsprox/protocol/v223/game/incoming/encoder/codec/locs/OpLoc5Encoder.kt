package net.rsprox.protocol.v223.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLoc
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v223.game.incoming.decoder.prot.GameClientProt

internal class OpLoc5Encoder : MessageEncoder<GameClientProt, OpLoc> {
    override val prot: GameClientProt = GameClientProt.OPLOC5

    override fun encode(
        buffer: JagByteBuf,
        message: OpLoc,
    ) {
        require(message.op == 5) { "OPLOC5 requires op 5" }
        buffer.p2Alt3(message.z)
        buffer.p2Alt2(message.id)
        buffer.p2Alt2(message.x)
        buffer.p1Alt2(message.controlKey.toInt())
    }
}
