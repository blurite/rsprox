package net.rsprox.protocol.v239.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.npcs.OpNpcV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v239.game.incoming.decoder.prot.GameClientProt

internal class OpNpc1V2Encoder : MessageEncoder<GameClientProt, OpNpcV2> {
    override val prot: GameClientProt = GameClientProt.OPNPC1_V2

    override fun encode(
        buffer: JagByteBuf,
        message: OpNpcV2,
    ) {
        require(message.op == 1) { "OPNPC1_V2 requires op 1" }
        buffer.p2Alt1(message.index)
        buffer.p1Alt2(message.subop)
        buffer.p1Alt3(message.controlKey.toInt())
    }
}
