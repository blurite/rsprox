package net.rsprox.protocol.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.buttons.If3Button

@Consistent
public class If3ButtonEncoder<P : ClientProt>(
    override val prot: P,
    private val operation: Int,
) : MessageEncoder<P, If3Button> {
    override fun encode(
        buffer: JagByteBuf,
        message: If3Button,
    ) {
        require(message.op == operation) { "Interface button operation must match its opcode" }
        buffer.p4(message.combinedId)
        buffer.p2(message.sub)
        buffer.p2(message.obj)
    }
}
