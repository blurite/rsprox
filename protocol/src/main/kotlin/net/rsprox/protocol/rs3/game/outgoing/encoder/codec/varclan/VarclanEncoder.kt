package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.varclan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.cache.api.rs3.Rs3VariableDomain
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.cache.writeServerVariable
import net.rsprox.protocol.rs3.game.outgoing.model.varclan.Varclan

@Consistent
public class VarclanEncoder<P : ServerProt>(
    override val prot: P,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<P, Varclan> {
    override fun encode(
        buffer: JagByteBuf,
        message: Varclan,
    ) {
        require(message.id == message.variable.id) { "Clan variable ID does not match packet ID" }
        buffer.writeServerVariable(requireNotNull(definitions), Rs3VariableDomain.CLAN, message.variable)
    }
}
