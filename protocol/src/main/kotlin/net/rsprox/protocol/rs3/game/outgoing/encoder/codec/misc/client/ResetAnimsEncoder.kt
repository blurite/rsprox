package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ResetAnims

@Consistent
public class ResetAnimsEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ResetAnims> {
    override fun encode(
        buffer: JagByteBuf,
        message: ResetAnims,
    ) {
        // This packet has no payload.
    }
}
