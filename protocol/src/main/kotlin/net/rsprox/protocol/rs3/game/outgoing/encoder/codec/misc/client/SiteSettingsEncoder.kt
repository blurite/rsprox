package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.SiteSettings

@Consistent
public class SiteSettingsEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SiteSettings> {
    override fun encode(
        buffer: JagByteBuf,
        message: SiteSettings,
    ) {
        buffer.pjstr(message.settings)
    }
}
