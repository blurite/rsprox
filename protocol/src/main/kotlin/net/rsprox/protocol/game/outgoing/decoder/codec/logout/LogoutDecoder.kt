package net.rsprox.protocol.game.outgoing.decoder.codec.logout

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.logout.Logout
import net.rsprox.protocol.session.Session

@Consistent
public class LogoutDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<Logout> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): Logout {
        return Logout
    }
}
