package net.rsprox.protocol.rs3v950.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.If3Button
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt

internal class If3ButtonEncoder(
    override val prot: GameClientProt,
    private val op: Int,
) : MessageEncoder<GameClientProt, If3Button> {
    override fun encode(
        buffer: JagByteBuf,
        message: If3Button,
    ) {
        require(message.op == op) { "Unexpected operation for $prot" }
        buffer.p3(message.obj)
        buffer.p4Alt3(message.combinedId)
        buffer.p2(message.slot)
    }
}
