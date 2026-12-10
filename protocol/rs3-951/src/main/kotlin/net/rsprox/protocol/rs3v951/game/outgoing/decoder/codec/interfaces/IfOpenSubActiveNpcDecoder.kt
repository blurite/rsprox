package net.rsprox.protocol.rs3v951.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedId
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveNpc
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubActiveNpcDecoder : ProxyMessageDecoder<IfOpenSubActiveNpc> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB_ACTIVE_NPC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSubActiveNpc {
        // The native handler skips these fixed spans; preserve bytes without inventing XTEA transforms.
        val interfaceId = buffer.g2Alt3()
        val firstReservedSpan = List(FIRST_RESERVED_SPAN_LENGTH) { buffer.g1() }
        val destinationCombinedId = buffer.gCombinedId()
        val secondReservedSpan = List(SECOND_RESERVED_SPAN_LENGTH) { buffer.g1() }
        val npcIndex = buffer.g2Alt3()
        val thirdReservedSpan = List(THIRD_RESERVED_SPAN_LENGTH) { buffer.g1() }
        val layer = buffer.g1Alt1()
        return IfOpenSubActiveNpc(
            legacyWord0 = null,
            npcIndex = npcIndex,
            interfaceId = interfaceId,
            legacyWord1 = null,
            destinationCombinedId = destinationCombinedId,
            legacyWord2 = null,
            legacyWord3 = null,
            layer = layer,
            reserved = firstReservedSpan + secondReservedSpan + thirdReservedSpan,
        )
    }

    private companion object {
        const val FIRST_RESERVED_SPAN_LENGTH = 8
        const val SECOND_RESERVED_SPAN_LENGTH = 4
        const val THIRD_RESERVED_SPAN_LENGTH = 4
    }
}
