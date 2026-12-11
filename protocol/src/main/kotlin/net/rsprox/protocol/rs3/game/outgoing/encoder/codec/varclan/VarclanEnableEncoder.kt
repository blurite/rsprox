package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.varclan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varclan.VarclanEnable

@Consistent
public class VarclanEnableEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, VarclanEnable> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarclanEnable,
    ) {
        // This packet has no payload.
    }
}
