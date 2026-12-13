package net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePObjDialog

@Consistent
public class ResumePObjDialogEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ResumePObjDialog> {
    override fun encode(
        buffer: JagByteBuf,
        message: ResumePObjDialog,
    ) {
        buffer.p2(message.obj)
    }
}
