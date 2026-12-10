package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt1
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveNpc
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubActiveNpcDecoder : ProxyMessageDecoder<IfOpenSubActiveNpc> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB_ACTIVE_NPC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSubActiveNpc {
        // The native handler skips these fixed spans; preserve bytes without inventing XTEA transforms.
        val layer = buffer.g1Alt3()
        val npcIndex = buffer.g2Alt2()
        val childId = buffer.g2Alt1()
        val reserved = ArrayList<Int>(RESERVED_LENGTH)
        repeat(FIRST_RESERVED_SPAN_LENGTH) {
            reserved += buffer.g1()
        }
        val destinationCombinedId = buffer.gCombinedIdAlt1()
        repeat(SECOND_RESERVED_SPAN_LENGTH) {
            reserved += buffer.g1()
        }
        repeat(THIRD_RESERVED_SPAN_LENGTH) {
            reserved += buffer.g1()
        }
        return IfOpenSubActiveNpc(
            legacyWord0 = null,
            npcIndex = npcIndex,
            childId = childId,
            legacyWord1 = null,
            destinationCombinedId = destinationCombinedId,
            legacyWord2 = null,
            legacyWord3 = null,
            layer = layer,
            reserved = reserved,
        )
    }

    private companion object {
        const val FIRST_RESERVED_SPAN_LENGTH = 8
        const val SECOND_RESERVED_SPAN_LENGTH = 4
        const val THIRD_RESERVED_SPAN_LENGTH = 4
        const val RESERVED_LENGTH =
            FIRST_RESERVED_SPAN_LENGTH + SECOND_RESERVED_SPAN_LENGTH + THIRD_RESERVED_SPAN_LENGTH
    }
}
