package net.rsprox.protocol.v230.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.npcs.OpNpc
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v230.game.incoming.decoder.prot.GameClientProt

internal class OpNpc1Encoder : MessageEncoder<GameClientProt, OpNpc> {
    override val prot: GameClientProt = GameClientProt.OPNPC1

    override fun encode(
        buffer: JagByteBuf,
        message: OpNpc,
    ) {
        require(message.op == 1) { "OPNPC1 requires op 1" }
        buffer.p1Alt2(message.controlKey.toInt())
        buffer.p2Alt2(message.index)
    }
}
