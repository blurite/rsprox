package net.rsprox.protocol.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.buttons.If1Button

@Consistent
public class If1ButtonEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, If1Button> {
    override fun encode(
        buffer: JagByteBuf,
        message: If1Button,
    ) {
        buffer.p4(message.combinedId)
    }
}
