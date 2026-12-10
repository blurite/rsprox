package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanChannelDelta
import net.rsprox.protocol.rs3v952beta.buffer.readNativeString
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class ClanChannelDeltaDecoder : ProxyMessageDecoder<ClanChannelDelta> {
    override val prot: ClientProt = GameServerProt.CLANCHANNEL_DELTA

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ClanChannelDelta {
        val channelIndex = buffer.g1s()
        val clanHash = buffer.g8()
        val updateNumber = buffer.g8()
        val records = mutableListOf<ClanChannelDelta.Record>()
        var unrecognizedRecordType: Int? = null
        while (true) {
            val type = buffer.g1()
            if (type == 0) break
            val record =
                when (type) {
                    ADD_MEMBER -> {
                        val sentinel = buffer.g1()
                        if (sentinel != NO_MEMBER_HASH) {
                            ClanChannelDelta.Rejected(type, sentinel)
                        } else {
                            val name = buffer.readNativeString()
                            val world = buffer.g2()
                            val rank = buffer.g1s()
                            val memberIdentity = buffer.g8()
                            ClanChannelDelta.Add(name, world, rank, memberIdentity)
                        }
                    }
                    REMOVE_MEMBER -> {
                        val index = buffer.g2()
                        val auxiliary = buffer.g1()
                        val sentinel = buffer.g1()
                        ClanChannelDelta.Remove(index, auxiliary, sentinel)
                    }
                    SET_HEADER -> {
                        val name = buffer.readNativeString()
                        val headerBoolean = buffer.g1() == 1
                        val kickRank = buffer.g1s()
                        val talkRank = buffer.g1s()
                        ClanChannelDelta.Header(name, headerBoolean, kickRank, talkRank)
                    }
                    UPDATE_MEMBER -> {
                        val unused = buffer.g1()
                        val index = buffer.g2()
                        val rank = buffer.g1s()
                        val world = buffer.g2()
                        val memberIdentity = buffer.g8()
                        val name = buffer.readNativeString()
                        val memberBoolean = buffer.g1() == 1
                        ClanChannelDelta.Member(unused, index, rank, world, memberIdentity, name, memberBoolean)
                    }
                    else -> {
                        unrecognizedRecordType = type
                        break
                    }
                }
            records += record
        }
        return ClanChannelDelta(
            channelIndex = channelIndex,
            discardedKey = clanHash,
            updateNumber = updateNumber,
            records = records,
            unrecognizedRecordType = unrecognizedRecordType,
        )
    }

    private companion object {
        const val ADD_MEMBER = 1
        const val REMOVE_MEMBER = 3
        const val SET_HEADER = 4
        const val UPDATE_MEMBER = 5
        const val NO_MEMBER_HASH = 0xFF
    }
}
