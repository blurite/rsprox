package net.rsprox.protocol.v243.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLocV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v243.game.incoming.decoder.prot.GameClientProt

internal class OpLoc2V3Encoder : MessageEncoder<GameClientProt, OpLocV3> {
    override val prot: GameClientProt = GameClientProt.OPLOC2_V3

    override fun encode(
        buffer: JagByteBuf,
        message: OpLocV3,
    ) {
        require(message.op == 2) { "OPLOC2_V3 requires op 2" }
        buffer.p2Alt2(message.z)
        buffer.p3(message.id)
        buffer.p2Alt1(message.x)
        buffer.p1Alt1(message.subop)
        buffer.p1Alt3(message.controlKey.toInt())
    }
}
