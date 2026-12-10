package net.rsprox.protocol.rs3v951beta.game.incoming.decoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.g2OrMinusOne
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfCrmViewOp
import net.rsprox.protocol.session.Session

internal class IfCrmViewOpDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<IfCrmViewOp> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfCrmViewOp {
        val combinedId = buffer.gCombinedIdAlt2()
        val behaviour3 = buffer.g4()
        val sub = buffer.g2OrMinusOne()
        val behaviour2 = buffer.g4Alt2()
        val crmServerTarget = buffer.g4Alt3()
        val behaviour1 = buffer.g4()
        return IfCrmViewOp(
            crmServerTarget = crmServerTarget,
            combinedId = combinedId,
            sub = sub,
            behaviour1 = behaviour1,
            behaviour2 = behaviour2,
            behaviour3 = behaviour3,
        )
    }
}
