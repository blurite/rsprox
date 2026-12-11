package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanChannelFull
import net.rsprox.protocol.toInt

@Consistent
public class ClanChannelFullEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ClanChannelFull> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClanChannelFull,
    ) {
        buffer.p1(message.channelIndex)
        val channel = message.channel ?: return
        buffer.p1(channel.flags)
        if (channel.flags and EXPLICIT_VERSION_FLAG != 0) {
            buffer.p1(channel.version)
        } else {
            require(channel.version == DEFAULT_VERSION)
        }
        buffer.p8(channel.discardedKey)
        buffer.p8(channel.updateNumber)
        buffer.pStringCp1252(channel.name)
        buffer.p1(channel.headerBoolean.toInt())
        buffer.p1(channel.talkRank)
        buffer.p1(channel.kickRank)
        require(channel.members.size <= UShort.MAX_VALUE.toInt())
        buffer.p2(channel.members.size)
        for (member in channel.members) {
            buffer.pStringCp1252(member.name)
            buffer.p1(member.rank)
            buffer.p2(member.world)
            if (channel.version >= MEMBER_FLAG_VERSION) {
                buffer.p1(requireNotNull(member.memberBoolean).toInt())
            }
        }
    }

    private companion object {
        const val EXPLICIT_VERSION_FLAG = 0x4
        const val DEFAULT_VERSION = 2
        const val MEMBER_FLAG_VERSION = 3
    }
}
