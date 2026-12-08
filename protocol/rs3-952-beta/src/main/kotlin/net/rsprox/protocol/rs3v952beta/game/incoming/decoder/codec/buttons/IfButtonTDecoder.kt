package net.rsprox.protocol.rs3v952beta.game.incoming.decoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfButtonT
import net.rsprox.protocol.session.Session

internal class IfButtonTDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<IfButtonT> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfButtonT {
        val selectedCombinedId = buffer.g4()
        val selectedObj = buffer.g3Alt1()
        val targetSub = buffer.g2Alt3()
        val targetCombinedId = buffer.g4Alt1()
        val targetObj = buffer.g3()
        val selectedSub = buffer.g2Alt1()
        return IfButtonT(
            selectedSub,
            selectedObj,
            targetCombinedId,
            targetSub,
            selectedCombinedId,
            targetObj,
        )
    }
}
