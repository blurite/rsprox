package net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActivePlayer
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubActivePlayerDecoder : ProxyMessageDecoder<IfOpenSubActivePlayer> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB_ACTIVE_PLAYER

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSubActivePlayer {
        // The native handler skips these fixed spans; preserve bytes without inventing XTEA transforms.
        val reserved = ArrayList<Int>(RESERVED_LENGTH)
        repeat(FIRST_RESERVED_SPAN_LENGTH) {
            reserved += buffer.g1()
        }
        val destinationCombinedId = buffer.gCombinedIdAlt2()
        repeat(SECOND_RESERVED_SPAN_LENGTH) {
            reserved += buffer.g1()
        }
        val layer = buffer.g1Alt2()
        repeat(THIRD_RESERVED_SPAN_LENGTH) {
            reserved += buffer.g1()
        }
        val childId = buffer.g2Alt1()
        val playerIndex = buffer.g2Alt1()
        repeat(FOURTH_RESERVED_SPAN_LENGTH) {
            reserved += buffer.g1()
        }
        return IfOpenSubActivePlayer(
            legacyWord0 = null,
            legacyWord1 = null,
            playerIndex = playerIndex,
            destinationCombinedId = destinationCombinedId,
            legacyWord2 = null,
            legacyWord3 = null,
            childId = childId,
            layer = layer,
            reserved = reserved,
        )
    }

    private companion object {
        const val FIRST_RESERVED_SPAN_LENGTH = 4
        const val SECOND_RESERVED_SPAN_LENGTH = 4
        const val THIRD_RESERVED_SPAN_LENGTH = 4
        const val FOURTH_RESERVED_SPAN_LENGTH = 4
        const val RESERVED_LENGTH =
            FIRST_RESERVED_SPAN_LENGTH + SECOND_RESERVED_SPAN_LENGTH + THIRD_RESERVED_SPAN_LENGTH +
                FOURTH_RESERVED_SPAN_LENGTH
    }
}
