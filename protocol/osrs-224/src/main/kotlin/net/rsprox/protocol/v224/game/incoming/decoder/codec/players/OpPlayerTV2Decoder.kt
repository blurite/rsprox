package net.rsprox.protocol.v224.game.incoming.decoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedId
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.players.OpPlayerTV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v224.game.incoming.decoder.prot.GameClientProt

internal class OpPlayerTV2Decoder : ProxyMessageDecoder<OpPlayerTV2> {
    override val prot: ClientProt = GameClientProt.OPPLAYERT_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): OpPlayerTV2 {
        val index = buffer.g2Alt3()
        val selectedSub = buffer.g2()
        val selectedObj = buffer.g2Alt1()
        val combinedId = buffer.gCombinedId()
        val controlKey = buffer.g1() == 1
        return OpPlayerTV2(
            index,
            controlKey,
            combinedId,
            selectedSub,
            selectedObj,
        )
    }
}
