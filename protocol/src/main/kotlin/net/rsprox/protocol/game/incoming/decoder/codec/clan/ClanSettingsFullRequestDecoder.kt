package net.rsprox.protocol.game.incoming.decoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.clan.ClanSettingsFullRequest
import net.rsprox.protocol.session.Session

@Consistent
public class ClanSettingsFullRequestDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ClanSettingsFullRequest> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ClanSettingsFullRequest {
        val clanId = buffer.g1s()
        return ClanSettingsFullRequest(clanId)
    }
}
