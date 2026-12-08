package net.rsprox.protocol.rs3v952beta.game.incoming.decoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.ApCoordT
import net.rsprox.protocol.session.Session

internal class ApCoordTDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ApCoordT> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ApCoordT {
        val selectedObj = buffer.g3Alt3()
        val selectedSub = buffer.g2Alt2()
        val z = buffer.g2()
        val x = buffer.g2Alt3()
        val selectedCombinedId = buffer.g4Alt2()
        return ApCoordT(
            selectedSub,
            selectedObj,
            selectedCombinedId,
            x,
            z,
        )
    }
}
