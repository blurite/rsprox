package net.rsprox.protocol.v238.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.npcs.OpNpcV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v238.game.incoming.decoder.prot.GameClientProt

internal class OpNpc4V2Encoder : MessageEncoder<GameClientProt, OpNpcV2> {
    override val prot: GameClientProt = GameClientProt.OPNPC4_V2

    override fun encode(
        buffer: JagByteBuf,
        message: OpNpcV2,
    ) {
        require(message.op == 4) { "OPNPC4_V2 requires op 4" }
        buffer.p1Alt2(message.controlKey.toInt())
        buffer.p2Alt3(message.index)
        buffer.p1Alt1(message.subop)
    }
}
