package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.account.FriendlistLoaded
import net.rsprox.protocol.session.Session

@Consistent
public class FriendlistLoadedDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<FriendlistLoaded> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): FriendlistLoaded {
        return FriendlistLoaded
    }
}
