package net.rsprox.protocol.rs3v950beta.game.incoming.decoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.unsignedShortOrMinusOne
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfCrmViewOp
import net.rsprox.protocol.session.Session

internal class IfCrmViewOpDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<IfCrmViewOp> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfCrmViewOp {
        val crmServerTarget = buffer.g4Alt1()
        val sub = buffer.g2Alt3().unsignedShortOrMinusOne()
        val behaviour1 = buffer.g4()
        val behaviour3 = buffer.g4Alt2()
        val combinedId = buffer.gCombinedIdAlt2()
        val behaviour2 = buffer.g4Alt2()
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
