package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.varclan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3VariableDomain
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.cache.readTypedVariable
import net.rsprox.protocol.rs3.game.outgoing.model.varclan.Varclan
import net.rsprox.protocol.session.Session

@Consistent
public class VarclanDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<Varclan> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): Varclan {
        val variable = buffer.readTypedVariable(session, Rs3VariableDomain.CLAN)
        return Varclan(variable.id, variable)
    }
}
