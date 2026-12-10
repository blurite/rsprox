package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedId
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveLoc
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubActiveLocDecoder : ProxyMessageDecoder<IfOpenSubActiveLoc> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB_ACTIVE_LOC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSubActiveLoc {
        val layer = buffer.g1Alt3()
        val firstReservedSpan = List(FIRST_RESERVED_SPAN_LENGTH) { buffer.g1() }
        val shapeAndRotation = buffer.g1()
        require(shapeAndRotation and 0x80 == 0) { "Extended location transforms do not fit the fixed packet" }
        val shape = (shapeAndRotation ushr 2) and 0x1F
        val rotation = shapeAndRotation and 0x3
        val secondReservedSpan = List(SECOND_RESERVED_SPAN_LENGTH) { buffer.g1() }
        val interfaceId = buffer.g2Alt1()
        val destinationCombinedId = buffer.gCombinedId()
        val thirdReservedSpan = List(THIRD_RESERVED_SPAN_LENGTH) { buffer.g1() }
        val coord = buffer.g4Alt2()
        val locId = buffer.g4()
        val fourthReservedSpan = List(FOURTH_RESERVED_SPAN_LENGTH) { buffer.g1() }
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
            reserved = firstReservedSpan + secondReservedSpan + thirdReservedSpan + fourthReservedSpan,
        )
    }

    private companion object {
        const val FIRST_RESERVED_SPAN_LENGTH = 4
        const val SECOND_RESERVED_SPAN_LENGTH = 4
        const val THIRD_RESERVED_SPAN_LENGTH = 4
        const val FOURTH_RESERVED_SPAN_LENGTH = 4
    }
}
