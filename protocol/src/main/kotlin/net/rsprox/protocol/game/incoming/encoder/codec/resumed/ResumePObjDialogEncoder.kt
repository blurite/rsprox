package net.rsprox.protocol.game.incoming.encoder.codec.resumed

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.resumed.ResumePObjDialog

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
