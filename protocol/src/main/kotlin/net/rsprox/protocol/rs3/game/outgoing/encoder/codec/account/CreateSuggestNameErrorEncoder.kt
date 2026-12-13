package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.account.CreateSuggestNameError

@Consistent
public class CreateSuggestNameErrorEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CreateSuggestNameError> {
    override fun encode(
        buffer: JagByteBuf,
        message: CreateSuggestNameError,
    ) {
        buffer.p1(message.response)
    }
}
