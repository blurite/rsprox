package net.rsprox.protocol.v223.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.npcs.OpNpc
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v223.game.incoming.decoder.prot.GameClientProt

internal class OpNpc3Encoder : MessageEncoder<GameClientProt, OpNpc> {
    override val prot: GameClientProt = GameClientProt.OPNPC3

    override fun encode(
        buffer: JagByteBuf,
        message: OpNpc,
    ) {
        require(message.op == 3) { "OPNPC3 requires op 3" }
        buffer.p2Alt3(message.index)
        buffer.p1Alt3(message.controlKey.toInt())
    }
}
