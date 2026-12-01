package net.rsprox.protocol.v226.game.incoming.decoder.codec.locs
import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt1
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.locs.OpLocTV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v226.game.incoming.decoder.prot.GameClientProt

internal class OpLocTV2Decoder : ProxyMessageDecoder<OpLocTV2> {
    override val prot: ClientProt = GameClientProt.OPLOCT_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): OpLocTV2 {
        val x = buffer.g2Alt2()
        val z = buffer.g2Alt1()
        val selectedCombinedId = buffer.gCombinedIdAlt1()
        val controlKey = buffer.g1Alt2() == 1
        val selectedObj = buffer.g2Alt3()
        val id = buffer.g2Alt3()
        val selectedSub = buffer.g2Alt3()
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
