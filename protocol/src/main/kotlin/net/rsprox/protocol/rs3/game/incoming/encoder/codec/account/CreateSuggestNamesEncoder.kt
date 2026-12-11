package net.rsprox.protocol.rs3.game.incoming.encoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.account.CreateSuggestNames

@Consistent
public class CreateSuggestNamesEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, CreateSuggestNames> {
    override fun encode(
        buffer: JagByteBuf,
        message: CreateSuggestNames,
    ) {
        // This packet has no payload.
    }
}
