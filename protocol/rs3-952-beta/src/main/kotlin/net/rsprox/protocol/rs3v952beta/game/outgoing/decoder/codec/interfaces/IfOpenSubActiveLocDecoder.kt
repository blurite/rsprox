package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveLoc
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubActiveLocDecoder : ProxyMessageDecoder<IfOpenSubActiveLoc> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB_ACTIVE_LOC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSubActiveLoc {
        val locId = buffer.g4()
        val coord = buffer.g4Alt1()
        val reserved = List(16) { buffer.g1() }
        val childId = buffer.g2Alt3()
        val componentHash = buffer.g4Alt2().toLong() and 0xFFFF_FFFFL
        val rawShapeRot = buffer.g1()
        val layer = buffer.g1Alt3()
        require(rawShapeRot and 0x80 == 0) { "Extended location transforms do not fit the fixed packet" }
        val shape = (rawShapeRot ushr 2) and 0x1F
        val rotation = rawShapeRot and 0x3
        return IfOpenSubActiveLoc(
            componentHash = componentHash,
            locId = locId,
            childId = childId,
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
}
