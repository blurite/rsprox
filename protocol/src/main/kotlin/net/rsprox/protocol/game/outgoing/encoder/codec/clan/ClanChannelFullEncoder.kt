package net.rsprox.protocol.game.outgoing.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.Base37
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelFull

@Consistent
public class ClanChannelFullEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ClanChannelFull> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClanChannelFull,
    ) {
        buffer.p1(message.clanType)
        val update = message.update as? ClanChannelFull.ClanChannelFullJoinUpdate ?: return
        buffer.p1(update.flags)
        if (update.hasVersion) buffer.p1(update.version)
        buffer.p8(update.clanHash)
        buffer.p8(update.updateNum)
        buffer.pjstr(update.clanName)
        buffer.pboolean(update.discardedBoolean)
        buffer.p1(update.kickRank)
        buffer.p1(update.talkRank)
        require(update.members.size <= UShort.MAX_VALUE.toInt()) { "Too many clan channel members" }
        buffer.p2(update.members.size)
        for (member in update.members) {
            if (update.useBase37Names) buffer.p8(Base37.encode(member.name))
            if (update.useDisplayNames) buffer.pjstr(member.name)
            buffer.p1(member.rank)
            buffer.p2(member.world)
            if (update.version >= 3) buffer.pboolean(member.discardedBoolean)
        }
    }
}
