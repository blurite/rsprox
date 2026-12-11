package net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveObj
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubActiveObjDecoder : ProxyMessageDecoder<IfOpenSubActiveObj> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB_ACTIVE_OBJ_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSubActiveObj {
        val interfaceId = buffer.g2Alt2()
        val xtea0 = buffer.g4Alt3()
        val objId = buffer.g3Alt3()
        val layer = buffer.g1()
        val destinationCombinedId = buffer.gCombinedIdAlt2()
        val xtea1 = buffer.g4()
        val coord = buffer.g4Alt2()
        val xtea2 = buffer.g4Alt1()
        val xtea3 = buffer.g4Alt1()

        return IfOpenSubActiveObj(
            destinationCombinedId = destinationCombinedId,
            interfaceId = interfaceId,
            objId = objId,
            layer = layer,
            coord = coord,
            xtea0 = xtea0,
            xtea1 = xtea1,
            xtea2 = xtea2,
            xtea3 = xtea3,
        )
    }
}
