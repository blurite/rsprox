package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.LastLoginInfo
import net.rsprox.protocol.session.Session

@Consistent
public class LastLoginInfoDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<LastLoginInfo> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): LastLoginInfo {
        val lastLogin = buffer.g4()
        return LastLoginInfo(
            lastLogin,
        )
    }
}
