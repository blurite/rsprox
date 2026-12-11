package net.rsprox.protocol.v223.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.npcs.OpNpc
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v223.game.incoming.decoder.prot.GameClientProt

internal class OpNpc4Encoder : MessageEncoder<GameClientProt, OpNpc> {
    override val prot: GameClientProt = GameClientProt.OPNPC4

    override fun encode(
        buffer: JagByteBuf,
        message: OpNpc,
    ) {
        require(message.op == 4) { "OPNPC4 requires op 4" }
        buffer.p1Alt1(message.controlKey.toInt())
        buffer.p2Alt1(message.index)
    }
}
