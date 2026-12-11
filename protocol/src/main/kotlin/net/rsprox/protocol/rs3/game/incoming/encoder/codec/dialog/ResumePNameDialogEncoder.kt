package net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePNameDialog

@Consistent
public class ResumePNameDialogEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ResumePNameDialog> {
    override fun encode(
        buffer: JagByteBuf,
        message: ResumePNameDialog,
    ) {
        buffer.pStringCp1252(message.value)
    }
}
