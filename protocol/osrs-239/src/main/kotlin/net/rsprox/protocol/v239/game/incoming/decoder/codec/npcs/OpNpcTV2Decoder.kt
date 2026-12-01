package net.rsprox.protocol.v239.game.incoming.decoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedId
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.npcs.OpNpcTV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v239.game.incoming.decoder.prot.GameClientProt

public class OpNpcTV2Decoder : ProxyMessageDecoder<OpNpcTV2> {
    override val prot: ClientProt = GameClientProt.OPNPCT_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): OpNpcTV2 {
        val controlKey = buffer.g1Alt2() == 1
        val selectedSub = buffer.g2()
        val index = buffer.g2Alt2()
        val selectedObj = buffer.g2()
        val selectedCombinedId = buffer.gCombinedId()
        return OpNpcTV2(
            index,
            controlKey,
            selectedCombinedId,
            selectedSub,
            selectedObj,
        )
    }
}
