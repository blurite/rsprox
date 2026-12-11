package net.rsprox.protocol.rs3v950beta.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.locs.OpLoc
import net.rsprox.protocol.rs3v950beta.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.toInt

internal class OpLocEncoder(
    override val prot: GameClientProt,
    private val op: Int,
) : MessageEncoder<GameClientProt, OpLoc> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpLoc,
    ) {
        require(message.op == op) { "Unexpected operation for $prot" }
        buffer.p1Alt3(message.controlKey.toInt())
        buffer.p4Alt2(message.id)
        buffer.p2Alt3(message.z)
        buffer.p2Alt2(message.x)
    }
}
