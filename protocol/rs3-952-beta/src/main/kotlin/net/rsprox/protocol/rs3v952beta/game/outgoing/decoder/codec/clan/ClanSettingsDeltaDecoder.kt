package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanSettingsDelta
import net.rsprox.protocol.rs3v952beta.buffer.readNativeString
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class ClanSettingsDeltaDecoder : ProxyMessageDecoder<ClanSettingsDelta> {
    override val prot: ClientProt = GameServerProt.CLANSETTINGS_DELTA

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ClanSettingsDelta {
        val channelIndex = buffer.g1s()
        val ownerHash = buffer.g8()
        val revision = buffer.g4()
        val records = mutableListOf<ClanSettingsDelta.Record>()
        var unrecognizedRecordType: Int? = null
        while (true) {
            val type = buffer.g1()
            if (type == 0) break
            val record =
                when (type) {
                    ADD_MEMBER_V1, ADD_BANNED, ADD_MEMBER_V2 -> {
                        val sentinel = buffer.g1()
                        if (sentinel != NO_MEMBER_HASH) {
                            ClanSettingsDelta.Rejected(type, sentinel)
                        } else {
                            val name = buffer.readNativeString()
                            val joinedDay = if (type == ADD_MEMBER_V2) buffer.g2() else null
                            ClanSettingsDelta.AddName(type, name, joinedDay)
                        }
                    }
                    SET_MEMBER_RANK -> ClanSettingsDelta.Rank(buffer.g2(), buffer.g1s())
                    SET_PERMISSIONS -> {
                        val allowGuests = buffer.g1() == 1
                        val rank0 = buffer.g1s()
                        val rank1 = buffer.g1s()
                        val rank2 = buffer.g1s()
                        val headerBoolean = buffer.g1() == 1
                        ClanSettingsDelta.Permissions(allowGuests, rank0, rank1, rank2, headerBoolean)
                    }
                    DELETE_MEMBER, DELETE_BANNED -> ClanSettingsDelta.Remove(type, buffer.g2())
                    SET_MEMBER_BITS -> ClanSettingsDelta.MemberBits(buffer.g2(), buffer.g4(), buffer.g1(), buffer.g1())
                    SET_INT_PARAMETER -> ClanSettingsDelta.IntParameter(buffer.g4(), buffer.g4())
                    SET_LONG_PARAMETER -> ClanSettingsDelta.LongParameter(buffer.g4(), buffer.g8())
                    SET_STRING_PARAMETER -> ClanSettingsDelta.StringParameter(buffer.g4(), buffer.readNativeString())
                    SET_INT_PARAMETER_BITS ->
                        ClanSettingsDelta.IntBits(
                            buffer.g4(),
                            buffer.g4(),
                            buffer.g1(),
                            buffer.g1(),
                        )
                    SET_NAME -> ClanSettingsDelta.Name(buffer.readNativeString(), buffer.g4())
                    SET_MEMBER_MUTED -> ClanSettingsDelta.Mute(buffer.g2(), buffer.g1() == 1)
                    else -> {
                        unrecognizedRecordType = type
                        break
                    }
                }
            records += record
        }
        return ClanSettingsDelta(
            channelIndex = channelIndex,
            discardedKey = ownerHash,
            revision = revision,
            records = records,
            unrecognizedRecordType = unrecognizedRecordType,
        )
    }

    private companion object {
        const val ADD_MEMBER_V1 = 1
        const val SET_MEMBER_RANK = 2
        const val ADD_BANNED = 3
        const val SET_PERMISSIONS = 4
        const val DELETE_MEMBER = 5
        const val DELETE_BANNED = 6
        const val SET_MEMBER_BITS = 7
        const val SET_INT_PARAMETER = 8
        const val SET_LONG_PARAMETER = 9
        const val SET_STRING_PARAMETER = 10
        const val SET_INT_PARAMETER_BITS = 11
        const val SET_NAME = 12
        const val ADD_MEMBER_V2 = 13
        const val SET_MEMBER_MUTED = 14
        const val NO_MEMBER_HASH = 0xFF
    }
}
