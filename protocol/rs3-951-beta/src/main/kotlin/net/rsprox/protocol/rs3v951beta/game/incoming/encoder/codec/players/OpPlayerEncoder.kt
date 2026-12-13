package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.players.OpPlayer
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.toInt

internal class OpPlayerEncoder(
    override val prot: GameClientProt,
    private val op: Int,
) : MessageEncoder<GameClientProt, OpPlayer> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpPlayer,
    ) {
        require(message.op == op) { "Unexpected operation for $prot" }
        buffer.p2Alt2(message.index)
        buffer.p1Alt1(message.controlKey.toInt())
    }
}
