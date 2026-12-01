package net.rsprox.protocol.v232.game.incoming.decoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.locs.OpLocTV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v232.game.incoming.decoder.prot.GameClientProt

public class OpLocTV2Decoder : ProxyMessageDecoder<OpLocTV2> {
    override val prot: ClientProt = GameClientProt.OPLOCT_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): OpLocTV2 {
        val controlKey = buffer.g1Alt3() == 1
        val selectedSub = buffer.g2Alt1()
        val x = buffer.g2Alt1()
        val id = buffer.g2Alt3()
        val z = buffer.g2()
        val selectedObj = buffer.g2Alt1()
        val selectedCombinedId = buffer.gCombinedIdAlt2()
        return OpLocTV2(
            id,
            x,
            z,
            controlKey,
            selectedCombinedId,
            selectedSub,
            selectedObj,
        )
    }
}
