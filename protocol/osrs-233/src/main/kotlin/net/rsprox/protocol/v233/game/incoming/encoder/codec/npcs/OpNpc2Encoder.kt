package net.rsprox.protocol.v233.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.npcs.OpNpc
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v233.game.incoming.decoder.prot.GameClientProt

internal class OpNpc2Encoder : MessageEncoder<GameClientProt, OpNpc> {
    override val prot: GameClientProt = GameClientProt.OPNPC2

    override fun encode(
        buffer: JagByteBuf,
        message: OpNpc,
    ) {
        require(message.op == 2) { "OPNPC2 requires op 2" }
        buffer.p2Alt2(message.index)
        buffer.p1Alt2(message.controlKey.toInt())
    }
}
