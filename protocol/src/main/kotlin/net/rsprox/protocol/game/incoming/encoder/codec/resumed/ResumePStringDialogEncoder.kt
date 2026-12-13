package net.rsprox.protocol.game.incoming.encoder.codec.resumed

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.resumed.ResumePStringDialog

@Consistent
public class ResumePStringDialogEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ResumePStringDialog> {
    override fun encode(
        buffer: JagByteBuf,
        message: ResumePStringDialog,
    ) {
        buffer.pjstr(message.string)
    }
}
