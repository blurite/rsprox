package net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.client.UidPassportResendRequest

@Consistent
public class UidPassportResendRequestEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, UidPassportResendRequest> {
    override fun encode(
        buffer: JagByteBuf,
        message: UidPassportResendRequest,
    ) {
        // This packet has no payload.
    }
}
