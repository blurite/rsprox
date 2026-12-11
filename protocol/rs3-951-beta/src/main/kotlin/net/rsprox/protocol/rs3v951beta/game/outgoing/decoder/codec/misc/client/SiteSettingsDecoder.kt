package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.SiteSettings
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class SiteSettingsDecoder : ProxyMessageDecoder<SiteSettings> {
    override val prot: ClientProt = GameServerProt.UPDATE_SITESETTINGS

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SiteSettings {
        return SiteSettings(buffer.gjstr())
    }
}
