package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.group

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3VariableDomain
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupDelta
import net.rsprox.protocol.rs3v950beta.buffer.readNativeString
import net.rsprox.protocol.rs3v950beta.cache.readTypedVariable
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class PlayerGroupDeltaDecoder : ProxyMessageDecoder<PlayerGroupDelta> {
    override val prot: ClientProt = GameServerProt.PLAYER_GROUP_DELTA

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): PlayerGroupDelta {
        val groupKey = buffer.g8()
        val revision = buffer.g4()
        val records = mutableListOf<PlayerGroupDelta.Record>()
        var unrecognizedRecordType: Int? = null
        while (true) {
            val type = buffer.g1()
            if (type == 0) break
            val record =
                when (type) {
                    ADD_MEMBER -> {
                        val sentinel = buffer.g1()
                        if (sentinel == RECORD_PRESENT) {
                            PlayerGroupDelta.AddMember(buffer.readPlayerGroupMember(true, session))
                        } else {
                            PlayerGroupDelta.Rejected(type, sentinel)
                        }
                    }
                    REMOVE_MEMBER -> PlayerGroupDelta.RemoveMember(buffer.g2())
                    ADD_BANNED -> {
                        val sentinel = buffer.g1()
                        if (sentinel == RECORD_PRESENT) {
                            PlayerGroupDelta.AddBanned(buffer.readNativeString())
                        } else {
                            PlayerGroupDelta.Rejected(type, sentinel)
                        }
                    }
                    REMOVE_BANNED -> PlayerGroupDelta.RemoveBanned(buffer.g2())
                    SET_MEMBER_RANK -> {
                        val memberIndex = buffer.g2()
                        val rank = buffer.g1()
                        PlayerGroupDelta.MemberByte35(memberIndex, rank)
                    }
                    SET_MEMBER_ONLINE -> PlayerGroupDelta.MemberWorld(buffer.g2(), buffer.g2())
                    SET_MEMBER_OFFLINE -> PlayerGroupDelta.MemberOffline(buffer.g2())
                    SET_MEMBER_READY -> {
                        val memberIndex = buffer.g2()
                        val ready = buffer.g1()
                        PlayerGroupDelta.MemberState(memberIndex, ready)
                    }
                    SET_GAME_LOADING -> PlayerGroupDelta.AllMembersState2
                    START_GAME -> PlayerGroupDelta.AllMembersState3
                    UPDATE_MEMBER_BASE -> {
                        val memberIndex = buffer.g2()
                        PlayerGroupDelta.UpdateMember(
                            memberIndex,
                            buffer.readPlayerGroupMember(false, session),
                        )
                    }
                    SET_VARIABLE -> {
                        val id = buffer.g2()
                        if (id == NO_VARIABLE_ID) {
                            PlayerGroupDelta.NoVariable
                        } else {
                            PlayerGroupDelta.Variable(
                                buffer.readTypedVariable(session, Rs3VariableDomain.PLAYER_GROUP, id),
                            )
                        }
                    }
                    SET_VARBIT -> {
                        val id = buffer.g3()
                        PlayerGroupDelta.Varbit(id, if (id == NO_VARBIT_ID) null else buffer.g4())
                    }
                    SET_MEMBER_TEAM -> {
                        val memberIndex = buffer.g2()
                        val team = buffer.g1()
                        PlayerGroupDelta.MemberByte3c(memberIndex, team)
                    }
                    else -> {
                        unrecognizedRecordType = type
                        break
                    }
                }
            records += record
        }
        return PlayerGroupDelta(groupKey, revision, records, unrecognizedRecordType)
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
