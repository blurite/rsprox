package net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePCountDialog

@Consistent
public class ResumePCountDialogEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ResumePCountDialog> {
    override fun encode(
        buffer: JagByteBuf,
        message: ResumePCountDialog,
    ) {
        buffer.p4(message.value)
    }
}
