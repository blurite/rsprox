package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSub
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubDecoder : ProxyMessageDecoder<IfOpenSub> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSub {
        // The native handler skips these fixed spans; preserve bytes without inventing XTEA transforms.
        val reserved = ArrayList<Int>(RESERVED_LENGTH)
        repeat(FIRST_RESERVED_SPAN_LENGTH) {
            reserved += buffer.g1()
        }
        val layer = buffer.g1Alt2()
        val destinationCombinedId = buffer.gCombinedIdAlt2()
        repeat(SECOND_RESERVED_SPAN_LENGTH) {
            reserved += buffer.g1()
        }
        val childId = buffer.g2()
        repeat(THIRD_RESERVED_SPAN_LENGTH) {
            reserved += buffer.g1()
        }
        repeat(FOURTH_RESERVED_SPAN_LENGTH) {
            reserved += buffer.g1()
        }
        return IfOpenSub(destinationCombinedId, childId, layer, reserved = reserved)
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
