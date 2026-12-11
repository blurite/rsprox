package net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePLongDialog

@Consistent
public class ResumePLongDialogEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ResumePLongDialog> {
    override fun encode(
        buffer: JagByteBuf,
        message: ResumePLongDialog,
    ) {
        buffer.p8(message.value)
    }
}
