package net.rsprox.protocol.game.outgoing.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.social.FriendListLoaded
import net.rsprox.protocol.session.Session

@Consistent
public class FriendListLoadedDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<FriendListLoaded> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): FriendListLoaded {
        return FriendListLoaded
    }
}
