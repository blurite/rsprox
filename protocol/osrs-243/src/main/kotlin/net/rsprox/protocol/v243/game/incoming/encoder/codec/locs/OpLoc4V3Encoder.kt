package net.rsprox.protocol.v243.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLocV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v243.game.incoming.decoder.prot.GameClientProt

internal class OpLoc4V3Encoder : MessageEncoder<GameClientProt, OpLocV3> {
    override val prot: GameClientProt = GameClientProt.OPLOC4_V3

    override fun encode(
        buffer: JagByteBuf,
        message: OpLocV3,
    ) {
        require(message.op == 4) { "OPLOC4_V3 requires op 4" }
        buffer.p3Alt3(message.id)
        buffer.p2(message.x)
        buffer.p1Alt2(message.controlKey.toInt())
        buffer.p2Alt3(message.z)
        buffer.p1Alt1(message.subop)
    }
}
