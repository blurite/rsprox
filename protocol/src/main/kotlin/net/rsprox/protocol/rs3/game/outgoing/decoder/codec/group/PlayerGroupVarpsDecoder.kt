package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.group

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3VariableDomain
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.cache.readTypedVariable
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupVarps
import net.rsprox.protocol.session.Session

@Consistent
public class PlayerGroupVarpsDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<PlayerGroupVarps> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): PlayerGroupVarps {
        val member = buffer.g2()
        val clear = buffer.g1()
        val variables =
            buildList {
                while (buffer.isReadable) {
                    add(buffer.readTypedVariable(session, Rs3VariableDomain.PLAYER))
                }
            }
        return PlayerGroupVarps(member, clear, variables)
    }
}
