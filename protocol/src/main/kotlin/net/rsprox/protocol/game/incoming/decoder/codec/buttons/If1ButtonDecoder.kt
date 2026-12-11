package net.rsprox.protocol.game.incoming.decoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprot.protocol.util.gCombinedId
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.buttons.If1Button
import net.rsprox.protocol.session.Session

@Consistent
public class If1ButtonDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<If1Button> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): If1Button {
        val combinedId = buffer.gCombinedId()
        return If1Button(combinedId)
    }
}
