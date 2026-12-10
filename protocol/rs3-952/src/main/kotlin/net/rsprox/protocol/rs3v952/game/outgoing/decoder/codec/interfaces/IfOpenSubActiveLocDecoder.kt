package net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveLoc
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubActiveLocDecoder : ProxyMessageDecoder<IfOpenSubActiveLoc> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB_ACTIVE_LOC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSubActiveLoc {
        val locId = buffer.g4()
        val coord = buffer.g4Alt1()
        val reserved = List(RESERVED_LENGTH) { buffer.g1() }
        val interfaceId = buffer.g2Alt3()
        val destinationCombinedId = buffer.gCombinedIdAlt2()
        val shapeAndRotation = buffer.g1()
        val layer = buffer.g1Alt3()
        require(shapeAndRotation and 0x80 == 0) { "Extended location transforms do not fit the fixed packet" }
        val shape = (shapeAndRotation ushr 2) and 0x1F
        val rotation = shapeAndRotation and 0x3
        return IfOpenSubActiveLoc(
            destinationCombinedId = destinationCombinedId,
            locId = locId,
            interfaceId = interfaceId,
            layer = layer,
            shape = shape,
            rotation = rotation,
            coord = coord,
            extra1 = null,
            extra2 = null,
            extra3 = null,
            extra4 = null,
            reserved = reserved,
        )
    }

    private companion object {
        const val RESERVED_LENGTH = 16
    }
}
