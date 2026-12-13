package net.rsprox.protocol.game.incoming.encoder.codec.resumed

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.resumed.ResumePNameDialog

@Consistent
public class ResumePNameDialogEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ResumePNameDialog> {
    override fun encode(
        buffer: JagByteBuf,
        message: ResumePNameDialog,
    ) {
        buffer.pjstr(message.name)
    }
}
