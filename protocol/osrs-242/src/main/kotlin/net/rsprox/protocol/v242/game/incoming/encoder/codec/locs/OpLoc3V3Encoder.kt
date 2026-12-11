package net.rsprox.protocol.v242.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLocV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v242.game.incoming.decoder.prot.GameClientProt

internal class OpLoc3V3Encoder : MessageEncoder<GameClientProt, OpLocV3> {
    override val prot: GameClientProt = GameClientProt.OPLOC3_V3

    override fun encode(
        buffer: JagByteBuf,
        message: OpLocV3,
    ) {
        require(message.op == 3) { "OPLOC3_V3 requires op 3" }
        buffer.p3Alt2(message.id)
        buffer.p2Alt1(message.z)
        buffer.p2Alt3(message.x)
        buffer.p1Alt1(message.controlKey.toInt())
        buffer.p1Alt1(message.subop)
    }
}
