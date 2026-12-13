package net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.client.NoTimeout

@Consistent
public class NoTimeoutEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, NoTimeout> {
    override fun encode(
        buffer: JagByteBuf,
        message: NoTimeout,
    ) {
        // This packet has no payload.
    }
}
