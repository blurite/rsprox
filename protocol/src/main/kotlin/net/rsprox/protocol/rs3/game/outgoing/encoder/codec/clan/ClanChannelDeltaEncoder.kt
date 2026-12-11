package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanChannelDelta
import net.rsprox.protocol.toInt

@Consistent
public class ClanChannelDeltaEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ClanChannelDelta> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClanChannelDelta,
    ) {
        buffer.p1(message.channelIndex)
        buffer.p8(message.discardedKey)
        buffer.p8(message.updateNumber)
        for (record in message.records) {
            when (record) {
                is ClanChannelDelta.Rejected -> {
                    buffer.p1(record.type)
                    buffer.p1(record.sentinel)
                }
                is ClanChannelDelta.Add -> {
                    buffer.p1(ADD_MEMBER)
                    buffer.p1(NO_MEMBER_HASH)
                    buffer.pStringCp1252(record.name)
                    buffer.p2(record.world)
                    buffer.p1(record.rank)
                    buffer.p8(record.memberIdentity)
                }
                is ClanChannelDelta.Remove -> {
                    buffer.p1(REMOVE_MEMBER)
                    buffer.p2(record.index)
                    buffer.p1(record.auxiliary)
                    buffer.p1(record.sentinel)
                }
                is ClanChannelDelta.Header -> {
                    buffer.p1(SET_HEADER)
                    buffer.pStringCp1252(record.name)
                    buffer.p1(record.headerBoolean.toInt())
                    buffer.p1(record.kickRank)
                    buffer.p1(record.talkRank)
                }
                is ClanChannelDelta.Member -> {
                    buffer.p1(UPDATE_MEMBER)
                    buffer.p1(record.unused)
                    buffer.p2(record.index)
                    buffer.p1(record.rank)
                    buffer.p2(record.world)
                    buffer.p8(record.memberIdentity)
                    buffer.pStringCp1252(record.name)
                    buffer.p1(record.memberBoolean.toInt())
                }
            }
        }
        buffer.p1(message.unrecognizedRecordType ?: 0)
    }

    private companion object {
        const val ADD_MEMBER = 1
        const val REMOVE_MEMBER = 3
        const val SET_HEADER = 4
        const val UPDATE_MEMBER = 5
        const val NO_MEMBER_HASH = 0xFF
    }
}
