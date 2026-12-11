package net.rsprox.protocol.game.incoming.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.clan.AffinedClanSettingsSetMutedFromChannel
import net.rsprox.protocol.toInt

@Consistent
public class AffinedClanSettingsSetMutedFromChannelEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, AffinedClanSettingsSetMutedFromChannel> {
    override fun encode(
        buffer: JagByteBuf,
        message: AffinedClanSettingsSetMutedFromChannel,
    ) {
        buffer.p1(message.clanId)
        buffer.p2(message.memberIndex)
        buffer.p1(message.muted.toInt())
        buffer.pjstr(message.name)
    }
}
