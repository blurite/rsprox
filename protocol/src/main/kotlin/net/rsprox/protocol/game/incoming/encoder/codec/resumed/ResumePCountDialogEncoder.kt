package net.rsprox.protocol.game.incoming.encoder.codec.resumed

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.resumed.ResumePCountDialog

@Consistent
public class ResumePCountDialogEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ResumePCountDialog> {
    override fun encode(
        buffer: JagByteBuf,
        message: ResumePCountDialog,
    ) {
        buffer.p4(message.count)
    }
}
