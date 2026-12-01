package net.rsprox.protocol.v225.game.incoming.decoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt3
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.objs.OpObjTV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v225.game.incoming.decoder.prot.GameClientProt

internal class OpObjTV2Decoder : ProxyMessageDecoder<OpObjTV2> {
    override val prot: ClientProt = GameClientProt.OPOBJT_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): OpObjTV2 {
        val controlKey = buffer.g1() == 1
        val id = buffer.g2Alt2()
        val selectedCombinedId = buffer.gCombinedIdAlt3()
        val selectedObj = buffer.g2Alt1()
        val x = buffer.g2Alt1()
        val selectedSub = buffer.g2Alt3()
        val z = buffer.g2Alt3()
        return OpObjTV2(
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
