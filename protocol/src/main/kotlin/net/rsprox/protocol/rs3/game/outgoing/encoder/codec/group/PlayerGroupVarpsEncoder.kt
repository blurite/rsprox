package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.group

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.cache.api.rs3.Rs3VariableDomain
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.cache.writeServerVariable
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupVarps

@Consistent
public class PlayerGroupVarpsEncoder<P : ServerProt>(
    override val prot: P,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<P, PlayerGroupVarps> {
    override fun encode(
        buffer: JagByteBuf,
        message: PlayerGroupVarps,
    ) {
        buffer.p2(message.memberIndex)
        buffer.p1(message.clear)
        val cache = requireNotNull(definitions)
        for (variable in message.variables) {
            buffer.writeServerVariable(cache, Rs3VariableDomain.PLAYER, variable)
        }
    }
}
