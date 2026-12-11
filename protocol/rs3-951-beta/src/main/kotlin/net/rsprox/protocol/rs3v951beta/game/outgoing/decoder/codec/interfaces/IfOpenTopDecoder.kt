package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenTop
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenTopDecoder : ProxyMessageDecoder<IfOpenTop> {
    override val prot: ClientProt = GameServerProt.IF_OPENTOP

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenTop {
        // The native handler skips these fixed spans; preserve bytes without inventing XTEA transforms.
        val reserved = ArrayList<Int>(RESERVED_LENGTH)
        repeat(FIRST_RESERVED_SPAN_LENGTH) {
            reserved += buffer.g1()
        }
        val interfaceId = buffer.g2Alt1()
        repeat(SECOND_RESERVED_SPAN_LENGTH) {
            reserved += buffer.g1()
        }
        return IfOpenTop(interfaceId = interfaceId, reserved = reserved)
    }

    private companion object {
        const val FIRST_RESERVED_SPAN_LENGTH = 5
        const val SECOND_RESERVED_SPAN_LENGTH = 12
        const val RESERVED_LENGTH = FIRST_RESERVED_SPAN_LENGTH + SECOND_RESERVED_SPAN_LENGTH
    }
}
