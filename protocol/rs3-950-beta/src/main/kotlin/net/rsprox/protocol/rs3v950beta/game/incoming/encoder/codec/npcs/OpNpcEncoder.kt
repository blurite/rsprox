package net.rsprox.protocol.rs3v950beta.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.npcs.OpNpc
import net.rsprox.protocol.rs3v950beta.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.toInt

internal class OpNpcEncoder(
    override val prot: GameClientProt,
    private val op: Int,
) : MessageEncoder<GameClientProt, OpNpc> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpNpc,
    ) {
        require(message.op == op) { "Unexpected operation for $prot" }
        buffer.p1(message.controlKey.toInt())
        buffer.p2Alt2(message.index)
    }
}
