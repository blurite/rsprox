package net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePHslDialog

@Consistent
public class ResumePHslDialogEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ResumePHslDialog> {
    override fun encode(
        buffer: JagByteBuf,
        message: ResumePHslDialog,
    ) {
        buffer.p2(message.hsl)
    }
}
