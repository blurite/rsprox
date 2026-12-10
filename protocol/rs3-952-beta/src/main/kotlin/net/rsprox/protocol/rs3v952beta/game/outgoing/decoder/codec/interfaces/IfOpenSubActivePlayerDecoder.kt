package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActivePlayer
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubActivePlayerDecoder : ProxyMessageDecoder<IfOpenSubActivePlayer> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB_ACTIVE_PLAYER

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSubActivePlayer {
        // The native handler skips these fixed spans; preserve bytes without inventing XTEA transforms.
        val firstReservedSpan = List(FIRST_RESERVED_SPAN_LENGTH) { buffer.g1() }
        val interfaceId = buffer.g2Alt1()
        val secondReservedSpan = List(SECOND_RESERVED_SPAN_LENGTH) { buffer.g1() }
        val playerIndex = buffer.g2Alt2()
        val destinationCombinedId = buffer.gCombinedIdAlt2()
        val thirdReservedSpan = List(THIRD_RESERVED_SPAN_LENGTH) { buffer.g1() }
        val layer = buffer.g1()
        return IfOpenSubActivePlayer(
            legacyWord0 = null,
            legacyWord1 = null,
            playerIndex = playerIndex,
            destinationCombinedId = destinationCombinedId,
            legacyWord2 = null,
            legacyWord3 = null,
            interfaceId = interfaceId,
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
