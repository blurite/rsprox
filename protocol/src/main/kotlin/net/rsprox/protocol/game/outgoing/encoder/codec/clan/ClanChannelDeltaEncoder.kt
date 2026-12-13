package net.rsprox.protocol.game.outgoing.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelDelta

@Consistent
public class ClanChannelDeltaEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ClanChannelDelta> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClanChannelDelta,
    ) {
        buffer.p1(message.clanType)
        buffer.p8(message.clanHash)
        buffer.p8(message.updateNum)
        for (event in message.events) {
            when (event) {
                is ClanChannelDelta.ClanChannelDeltaAddUserEvent -> {
                    buffer.p1(1)
                    buffer.p1(0xFF)
                    buffer.pjstr(event.name)
                    buffer.p2(event.world)
                    buffer.p1(event.rank)
                    buffer.p8(0L)
                }
                is ClanChannelDelta.ClanChannelDeltaUpdateUserDetailsEvent -> {
                    buffer.p1(2)
                    buffer.writeClanChannelMember(event.index, event.rank, event.world, event.name)
                }
                is ClanChannelDelta.ClanChannelDeltaDeleteUserEvent -> {
                    buffer.p1(3)
                    buffer.p2(event.index)
                    buffer.p1(0)
                    buffer.p1(0xFF)
                }
                is ClanChannelDelta.ClanChannelDeltaUpdateBaseSettingsEvent -> {
                    buffer.p1(4)
                    buffer.pjstrnull(event.clanName)
                    if (event.clanName != null) {
                        buffer.p1(0)
                        buffer.p1(event.talkRank)
                        buffer.p1(event.kickRank)
                    }
                }
                is ClanChannelDelta.ClanChannelDeltaUpdateUserDetailsV2Event -> {
                    buffer.p1(5)
                    buffer.p1(0)
                    buffer.writeClanChannelMember(event.index, event.rank, event.world, event.name)
                    buffer.p1(0)
                }
            }
        }
        buffer.p1(0)
    }
}
