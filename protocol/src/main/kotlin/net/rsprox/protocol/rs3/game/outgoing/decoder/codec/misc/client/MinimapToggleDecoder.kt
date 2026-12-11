package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.MinimapToggle
import net.rsprox.protocol.session.Session

@Consistent
public class MinimapToggleDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<MinimapToggle> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): MinimapToggle {
        val state = buffer.g1()
        return MinimapToggle(state)
    }
}
