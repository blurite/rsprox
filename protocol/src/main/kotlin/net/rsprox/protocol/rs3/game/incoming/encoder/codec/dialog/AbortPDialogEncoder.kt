package net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.dialog.AbortPDialog

@Consistent
public class AbortPDialogEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, AbortPDialog> {
    override fun encode(
        buffer: JagByteBuf,
        message: AbortPDialog,
    ) {
        // This packet has no payload.
    }
}
