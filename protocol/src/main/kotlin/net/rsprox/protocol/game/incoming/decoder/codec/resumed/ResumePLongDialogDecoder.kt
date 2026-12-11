package net.rsprox.protocol.game.incoming.decoder.codec.resumed

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.resumed.ResumePLongDialog
import net.rsprox.protocol.session.Session

@Consistent
public class ResumePLongDialogDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ResumePLongDialog> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ResumePLongDialog {
        val count = buffer.g8()
        return ResumePLongDialog(count)
    }
}
