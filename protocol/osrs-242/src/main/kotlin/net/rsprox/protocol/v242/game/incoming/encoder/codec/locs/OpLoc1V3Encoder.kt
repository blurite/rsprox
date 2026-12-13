package net.rsprox.protocol.v242.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLocV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v242.game.incoming.decoder.prot.GameClientProt

internal class OpLoc1V3Encoder : MessageEncoder<GameClientProt, OpLocV3> {
    override val prot: GameClientProt = GameClientProt.OPLOC1_V3

    override fun encode(
        buffer: JagByteBuf,
        message: OpLocV3,
    ) {
        require(message.op == 1) { "OPLOC1_V3 requires op 1" }
        buffer.p1Alt3(message.subop)
        buffer.p2(message.z)
        buffer.p2Alt3(message.x)
        buffer.p3(message.id)
        buffer.p1(message.controlKey.toInt())
    }
}
