package net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.g2OrMinusOne
import net.rsprox.protocol.common.unsignedShortOrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetEvents
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetEventsDecoder : ProxyMessageDecoder<IfSetEvents> {
    override val prot: ClientProt = GameServerProt.IF_SETEVENTS

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetEvents {
        val fromSlot = buffer.g2Alt1().unsignedShortOrMinusOne()
        val combinedId = buffer.gCombinedIdAlt2()
        val settings = buffer.g4Alt3()
        val toSlot = buffer.g2OrMinusOne()
        return IfSetEvents(
            combinedId,
            fromSlot,
            toSlot,
            settings,
        )
    }
}
