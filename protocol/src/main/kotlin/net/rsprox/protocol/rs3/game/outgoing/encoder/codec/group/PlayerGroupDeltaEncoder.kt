package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.group

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.cache.api.rs3.Rs3VariableDomain
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.cache.writeServerVariable
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupDelta

@Consistent
public class PlayerGroupDeltaEncoder<P : ServerProt>(
    override val prot: P,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<P, PlayerGroupDelta> {
    override fun encode(
        buffer: JagByteBuf,
        message: PlayerGroupDelta,
    ) {
        buffer.p8(message.discardedKey)
        buffer.p4(message.revision)
        for (record in message.records) {
            when (record) {
                is PlayerGroupDelta.Rejected -> {
                    buffer.p1(record.type)
                    buffer.p1(record.sentinel)
                }
                is PlayerGroupDelta.AddMember -> {
                    buffer.p1(ADD_MEMBER)
                    buffer.p1(RECORD_PRESENT)
                    buffer.writePlayerGroupMember(record.member, true, definitions)
                }
                is PlayerGroupDelta.RemoveMember -> {
                    buffer.p1(REMOVE_MEMBER)
                    buffer.p2(record.memberIndex)
                }
                is PlayerGroupDelta.AddBanned -> {
                    buffer.p1(ADD_BANNED)
                    buffer.p1(RECORD_PRESENT)
                    buffer.pStringCp1252(record.name)
                }
                is PlayerGroupDelta.RemoveBanned -> {
                    buffer.p1(REMOVE_BANNED)
                    buffer.p2(record.bannedIndex)
                }
                is PlayerGroupDelta.MemberByte35 -> {
                    buffer.p1(SET_MEMBER_RANK)
                    buffer.p2(record.memberIndex)
                    buffer.p1(record.value)
                }
                is PlayerGroupDelta.MemberWorld -> {
                    buffer.p1(SET_MEMBER_ONLINE)
                    buffer.p2(record.memberIndex)
                    buffer.p2(record.world)
                }
                is PlayerGroupDelta.MemberOffline -> {
                    buffer.p1(SET_MEMBER_OFFLINE)
                    buffer.p2(record.memberIndex)
                }
                is PlayerGroupDelta.MemberState -> {
                    buffer.p1(SET_MEMBER_READY)
                    buffer.p2(record.memberIndex)
                    buffer.p1(record.value)
                }
                PlayerGroupDelta.AllMembersState2 -> {
                    buffer.p1(SET_GAME_LOADING)
                }
                PlayerGroupDelta.AllMembersState3 -> {
                    buffer.p1(START_GAME)
                }
                is PlayerGroupDelta.UpdateMember -> {
                    buffer.p1(UPDATE_MEMBER_BASE)
                    buffer.p2(record.memberIndex)
                    buffer.writePlayerGroupMember(record.member, false, definitions)
                }
                is PlayerGroupDelta.Variable -> {
                    buffer.p1(SET_VARIABLE)
                    buffer.writeServerVariable(
                        requireNotNull(definitions),
                        Rs3VariableDomain.PLAYER_GROUP,
                        record.variable,
                    )
                }
                PlayerGroupDelta.NoVariable -> {
                    buffer.p1(SET_VARIABLE)
                    buffer.p2(NO_VARIABLE_ID)
                }
                is PlayerGroupDelta.Varbit -> {
                    buffer.p1(SET_VARBIT)
                    buffer.p3(record.id)
                    if (record.id != NO_VARBIT_ID) {
                        buffer.p4(requireNotNull(record.value))
                    }
                }
                is PlayerGroupDelta.MemberByte3c -> {
                    buffer.p1(SET_MEMBER_TEAM)
                    buffer.p2(record.memberIndex)
                    buffer.p1(record.value)
                }
            }
        }
        buffer.p1(message.unrecognizedRecordType ?: 0)
    }

    private companion object {
        const val ADD_MEMBER = 1
        const val REMOVE_MEMBER = 2
        const val ADD_BANNED = 3
        const val REMOVE_BANNED = 4
        const val SET_MEMBER_RANK = 5
        const val SET_MEMBER_ONLINE = 6
        const val SET_MEMBER_OFFLINE = 7
        const val SET_MEMBER_READY = 8
        const val SET_GAME_LOADING = 9
        const val START_GAME = 10
        const val UPDATE_MEMBER_BASE = 11
        const val SET_VARIABLE = 12
        const val SET_VARBIT = 13
        const val SET_MEMBER_TEAM = 14
        const val RECORD_PRESENT = 0xFF
        const val NO_VARIABLE_ID = 0xFFFF
        const val NO_VARBIT_ID = 0xFFFFFF
    }
}
