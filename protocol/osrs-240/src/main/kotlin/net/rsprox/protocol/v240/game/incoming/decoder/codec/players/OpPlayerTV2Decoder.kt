package net.rsprox.protocol.v240.game.incoming.decoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.players.OpPlayerTV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v240.game.incoming.decoder.prot.GameClientProt

public class OpPlayerTV2Decoder : ProxyMessageDecoder<OpPlayerTV2> {
    override val prot: ClientProt = GameClientProt.OPPLAYERT_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): OpPlayerTV2 {
        val controlKey = buffer.g1Alt2() == 1
        val selectedSub = buffer.g2Alt1()
        val selectedCombinedId = buffer.gCombinedIdAlt2()
        val selectedObj = buffer.g2Alt1()
        val index = buffer.g2Alt3()
        return OpPlayerTV2(
            index,
            controlKey,
            selectedCombinedId,
            selectedSub,
            selectedObj,
        )
    }
}
