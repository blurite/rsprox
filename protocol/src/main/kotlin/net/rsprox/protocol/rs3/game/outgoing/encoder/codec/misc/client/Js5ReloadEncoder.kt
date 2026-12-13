package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.Js5Reload

@Consistent
public class Js5ReloadEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, Js5Reload> {
    override fun encode(
        buffer: JagByteBuf,
        message: Js5Reload,
    ) {
        // This packet has no payload.
    }
}
