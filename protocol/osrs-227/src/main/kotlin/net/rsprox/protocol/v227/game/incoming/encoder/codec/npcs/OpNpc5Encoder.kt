package net.rsprox.protocol.v227.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.npcs.OpNpc
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v227.game.incoming.decoder.prot.GameClientProt

internal class OpNpc5Encoder : MessageEncoder<GameClientProt, OpNpc> {
    override val prot: GameClientProt = GameClientProt.OPNPC5

    override fun encode(
        buffer: JagByteBuf,
        message: OpNpc,
    ) {
        require(message.op == 5) { "OPNPC5 requires op 5" }
        buffer.p2Alt1(message.index)
        buffer.p1Alt1(message.controlKey.toInt())
    }
}
