package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.group

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.cache.api.rs3.Rs3VariableDomain
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.cache.writeServerVariable
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupFull
import net.rsprox.protocol.toInt

@Consistent
public class PlayerGroupFullEncoder<P : ServerProt>(
    override val prot: P,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<P, PlayerGroupFull> {
    override fun encode(
        buffer: JagByteBuf,
        message: PlayerGroupFull,
    ) {
        val version = message.version ?: return
        buffer.p1(version)
        if (version > MAX_GROUP_VERSION) {
            require(message.group == null)
            return
        }
        val group = requireNotNull(message.group)
        buffer.p1(group.flags)
        buffer.p4(group.updateNumber)
        buffer.p8(group.creationTimeMillis)
        buffer.pStringCp1252(group.displayName)
        buffer.p2(group.maxSize)
        buffer.p4(group.unknownInt)
        buffer.p8(group.unknownLong)
        require(group.members.size <= UShort.MAX_VALUE.toInt())
        buffer.p2(group.members.size)
        val named = group.flags and USE_DISPLAY_NAMES_FLAG != 0
        for (member in group.members) {
            buffer.writePlayerGroupMember(member, named, definitions)
        }
        require(group.bannedNames.size <= UShort.MAX_VALUE.toInt())
        buffer.p2(group.bannedNames.size)
        for (name in group.bannedNames) {
            buffer.pStringCp1252(name)
        }
        require(group.variables.size <= UShort.MAX_VALUE.toInt())
        buffer.p2(group.variables.size)
        for (variable in group.variables) {
            buffer.writeServerVariable(requireNotNull(definitions), Rs3VariableDomain.PLAYER_GROUP, variable)
        }
    }

    private companion object {
        const val MAX_GROUP_VERSION = 1
        const val USE_DISPLAY_NAMES_FLAG = 0x4
    }
}
