package net.rsprox.protocol.rs3v951beta.game.incoming.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.social.ClanKickUser
import net.rsprox.protocol.rs3v951beta.buffer.readNativeString
import net.rsprox.protocol.session.Session

@Consistent
internal class ClanKickUserDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ClanKickUser> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ClanKickUser {
        val name = buffer.readNativeString()
        return ClanKickUser(
            name,
        )
    }
}
