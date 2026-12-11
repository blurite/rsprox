package net.rsprox.protocol.game.incoming.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.clan.AffinedClanSettingsAddBannedFromChannel

@Consistent
public class AffinedClanSettingsAddBannedFromChannelEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, AffinedClanSettingsAddBannedFromChannel> {
    override fun encode(
        buffer: JagByteBuf,
        message: AffinedClanSettingsAddBannedFromChannel,
    ) {
        buffer.p1(message.clanId)
        buffer.p2(message.memberIndex)
        buffer.pjstr(message.name)
    }
}
