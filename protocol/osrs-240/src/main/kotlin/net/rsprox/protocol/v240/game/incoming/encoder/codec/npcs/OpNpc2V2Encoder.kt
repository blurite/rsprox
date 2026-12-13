package net.rsprox.protocol.v240.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.npcs.OpNpcV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v240.game.incoming.decoder.prot.GameClientProt

internal class OpNpc2V2Encoder : MessageEncoder<GameClientProt, OpNpcV2> {
    override val prot: GameClientProt = GameClientProt.OPNPC2_V2

    override fun encode(
        buffer: JagByteBuf,
        message: OpNpcV2,
    ) {
        require(message.op == 2) { "OPNPC2_V2 requires op 2" }
        buffer.p2Alt1(message.index)
        buffer.p1Alt1(message.subop)
        buffer.p1Alt3(message.controlKey.toInt())
    }
}
