package net.rsprox.protocol.rs3v952beta.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.If3Button
import net.rsprox.protocol.rs3v952beta.game.incoming.decoder.prot.GameClientProt

internal class If3ButtonEncoder(
    override val prot: GameClientProt,
    private val op: Int,
) : MessageEncoder<GameClientProt, If3Button> {
    override fun encode(
        buffer: JagByteBuf,
        message: If3Button,
    ) {
        require(message.op == op) { "Unexpected operation for $prot" }
        buffer.p3Alt1(message.obj)
        buffer.p4Alt2(message.combinedId)
        buffer.p2Alt2(message.slot)
    }
}
