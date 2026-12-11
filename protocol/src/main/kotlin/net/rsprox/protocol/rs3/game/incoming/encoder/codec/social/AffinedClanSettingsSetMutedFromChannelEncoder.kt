package net.rsprox.protocol.rs3.game.incoming.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.social.AffinedClanSettingsSetMutedFromChannel

@Consistent
public class AffinedClanSettingsSetMutedFromChannelEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, AffinedClanSettingsSetMutedFromChannel> {
    override fun encode(
        buffer: JagByteBuf,
        message: AffinedClanSettingsSetMutedFromChannel,
    ) {
        buffer.p1(message.channel)
        buffer.p2(message.member)
        buffer.p1(message.muted)
        buffer.pStringCp1252(message.name)
    }
}
