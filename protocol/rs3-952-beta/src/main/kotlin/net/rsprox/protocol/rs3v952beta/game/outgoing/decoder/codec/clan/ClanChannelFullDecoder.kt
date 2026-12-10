package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanChannelFull
import net.rsprox.protocol.rs3v952beta.buffer.readNativeString
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class ClanChannelFullDecoder : ProxyMessageDecoder<ClanChannelFull> {
    override val prot: ClientProt = GameServerProt.CLANCHANNEL_FULL

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ClanChannelFull {
        val channelIndex = buffer.g1s()
        if (!buffer.isReadable) return ClanChannelFull(channelIndex, null)
        val flags = buffer.g1()
        val version = if (flags and EXPLICIT_VERSION_FLAG != 0) buffer.g1() else DEFAULT_VERSION
        val clanHash = buffer.g8()
        val updateNumber = buffer.g8()
        val name = buffer.readNativeString()
        val headerBoolean = buffer.g1() == 1
        val talkRank = buffer.g1s()
        val kickRank = buffer.g1s()
        val count = buffer.g2()
        val minimumMemberSize = if (version >= MEMBER_FLAG_VERSION) 5 else 4
        require(count <= buffer.readableBytes() / minimumMemberSize) { "Truncated clan-channel members" }
        // Native always transmits names, without the optional hashes used by other clients.
        val members =
            List(count) {
                val memberName = buffer.readNativeString()
                val rank = buffer.g1s()
                val world = buffer.g2()
                val memberBoolean = if (version >= MEMBER_FLAG_VERSION) buffer.g1() == 1 else null
                ClanChannelFull.Member(memberName, rank, world, memberBoolean)
            }
        return ClanChannelFull(
            channelIndex,
            ClanChannelFull.Channel(
                flags = flags,
                version = version,
                discardedKey = clanHash,
                updateNumber = updateNumber,
                name = name,
                headerBoolean = headerBoolean,
                talkRank = talkRank,
                kickRank = kickRank,
                members = members,
            ),
        )
    }

    private companion object {
        const val EXPLICIT_VERSION_FLAG = 0x4
        const val DEFAULT_VERSION = 2
        const val MEMBER_FLAG_VERSION = 3
    }
}
