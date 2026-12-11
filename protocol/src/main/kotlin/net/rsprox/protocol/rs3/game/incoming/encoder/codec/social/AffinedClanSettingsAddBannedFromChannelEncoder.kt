package net.rsprox.protocol.rs3.game.incoming.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.social.AffinedClanSettingsAddBannedFromChannel

@Consistent
public class AffinedClanSettingsAddBannedFromChannelEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, AffinedClanSettingsAddBannedFromChannel> {
    override fun encode(
        buffer: JagByteBuf,
        message: AffinedClanSettingsAddBannedFromChannel,
    ) {
        buffer.p1(message.channel)
        buffer.p2(message.member)
        buffer.pStringCp1252(message.name)
    }
}
