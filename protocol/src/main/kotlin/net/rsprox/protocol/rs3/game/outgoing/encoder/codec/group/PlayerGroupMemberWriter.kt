package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.group

import net.rsprot.buffer.JagByteBuf
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.cache.api.rs3.Rs3VariableDomain
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.cache.writeServerVariable
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupMember

internal fun JagByteBuf.writePlayerGroupMember(
    member: PlayerGroupMember,
    named: Boolean,
    definitions: Rs3PacketDefinitions?,
) {
    if (named) {
        pStringCp1252(requireNotNull(member.name))
    }
    p1(member.flags)
    require(member.experience.size <= UByte.MAX_VALUE.toInt())
    p1(member.experience.size)
    for (experience in member.experience) {
        p4(experience)
    }
    require(member.variables.size <= UShort.MAX_VALUE.toInt())
    p2(member.variables.size)
    for (variable in member.variables) {
        writeServerVariable(requireNotNull(definitions), Rs3VariableDomain.PLAYER, variable)
    }
    p2(member.lastSeenNodeId)
    p1(member.rank)
    p1(member.status)
    p1(member.team)
}
