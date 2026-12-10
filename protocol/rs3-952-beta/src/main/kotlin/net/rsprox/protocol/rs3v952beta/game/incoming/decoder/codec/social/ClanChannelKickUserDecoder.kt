package net.rsprox.protocol.rs3v952beta.game.incoming.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.social.ClanChannelKickUser
import net.rsprox.protocol.rs3v952beta.buffer.readNativeString
import net.rsprox.protocol.session.Session

@Consistent
internal class ClanChannelKickUserDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ClanChannelKickUser> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ClanChannelKickUser {
        val channel = buffer.g1()
        val member = buffer.g2()
        val name = buffer.readNativeString()
        return ClanChannelKickUser(
            channel,
            member,
            name,
        )
    }
}
