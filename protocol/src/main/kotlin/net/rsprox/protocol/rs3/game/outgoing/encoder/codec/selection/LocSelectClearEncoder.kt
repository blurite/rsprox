package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.selection

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.selection.LocSelectClear

@Consistent
public class LocSelectClearEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, LocSelectClear> {
    override fun encode(
        buffer: JagByteBuf,
        message: LocSelectClear,
    ) {
        // This packet has no payload.
    }
}
