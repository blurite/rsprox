package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanSettingsDelta
import net.rsprox.protocol.toInt

@Consistent
public class ClanSettingsDeltaEncoder<P : ServerProt>(
    override val prot: P,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<P, ClanSettingsDelta> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClanSettingsDelta,
    ) {
        buffer.p1(message.channelIndex)
        buffer.p8(message.discardedKey)
        buffer.p4(message.revision)
        for (record in message.records) {
            when (record) {
                is ClanSettingsDelta.Rejected -> {
                    buffer.p1(record.type)
                    buffer.p1(record.sentinel)
                }
                is ClanSettingsDelta.AddName -> {
                    buffer.p1(record.type)
                    buffer.p1(NO_MEMBER_HASH)
                    buffer.pStringCp1252(record.name)
                    if (record.type == ADD_MEMBER_V2) {
                        buffer.p2(requireNotNull(record.joinedDay))
                    }
                }
                is ClanSettingsDelta.Rank -> {
                    buffer.p1(SET_MEMBER_RANK)
                    buffer.p2(record.index)
                    buffer.p1(record.rank)
                }
                is ClanSettingsDelta.Permissions -> {
                    buffer.p1(SET_PERMISSIONS)
                    buffer.p1(record.allowGuests.toInt())
                    buffer.p1(record.rank0)
                    buffer.p1(record.rank1)
                    buffer.p1(record.rank2)
                    buffer.p1(record.headerBoolean.toInt())
                }
                is ClanSettingsDelta.Remove -> {
                    buffer.p1(record.type)
                    buffer.p2(record.index)
                }
                is ClanSettingsDelta.MemberBits -> {
                    buffer.p1(SET_MEMBER_BITS)
                    buffer.p2(record.index)
                    buffer.p4(record.value)
                    buffer.p1(record.start)
                    buffer.p1(record.end)
                }
                is ClanSettingsDelta.IntParameter -> {
                    buffer.p1(SET_INT_PARAMETER)
                    buffer.p4(record.key)
                    buffer.p4(record.value)
                }
                is ClanSettingsDelta.LongParameter -> {
                    buffer.p1(SET_LONG_PARAMETER)
                    buffer.p4(record.key)
                    buffer.p8(record.value)
                }
                is ClanSettingsDelta.StringParameter -> {
                    buffer.p1(SET_STRING_PARAMETER)
                    buffer.p4(record.key)
                    buffer.pStringCp1252(record.value)
                }
                is ClanSettingsDelta.IntBits -> {
                    buffer.p1(SET_INT_PARAMETER_BITS)
                    buffer.p4(record.key)
                    buffer.p4(record.value)
                    buffer.p1(record.start)
                    buffer.p1(record.end)
                }
                is ClanSettingsDelta.Name -> {
                    buffer.p1(SET_NAME)
                    buffer.pStringCp1252(record.name)
                    buffer.p4(record.extra)
                }
                is ClanSettingsDelta.Mute -> {
                    buffer.p1(SET_MEMBER_MUTED)
                    buffer.p2(record.index)
                    buffer.p1(record.muted.toInt())
                }
            }
        }
        buffer.p1(message.unrecognizedRecordType ?: 0)
    }

    private companion object {
        const val SET_MEMBER_RANK = 2
        const val SET_PERMISSIONS = 4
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
