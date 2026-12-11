package net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt3
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveLoc
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubActiveLocDecoder : ProxyMessageDecoder<IfOpenSubActiveLoc> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB_ACTIVE_LOC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSubActiveLoc {
        val shapeAndRotation = buffer.g1()
        val shape = (shapeAndRotation ushr 2) and 0x1F
        val rotation = shapeAndRotation and 0x3

        val destinationCombinedId = buffer.gCombinedIdAlt3()
        val xtea0 = buffer.g4Alt2()
        val layer = buffer.g1Alt1()
        val coord = buffer.g4Alt2()
        val locId = buffer.g4()
        val xtea1 = buffer.g4Alt2()
        val interfaceId = buffer.g2Alt2()
        val xtea2 = buffer.g4Alt3()
        val xtea3 = buffer.g4Alt1()

        return IfOpenSubActiveLoc(
            destinationCombinedId = destinationCombinedId,
            locId = locId,
            interfaceId = interfaceId,
            layer = layer,
            shape = shape,
            rotation = rotation,
            coord = coord,
            xtea0 = xtea0,
            xtea1 = xtea1,
            xtea2 = xtea2,
            xtea3 = xtea3,
        )
    }
}
