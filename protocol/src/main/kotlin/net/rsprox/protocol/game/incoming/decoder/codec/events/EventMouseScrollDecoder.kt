package net.rsprox.protocol.game.incoming.decoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.events.EventMouseScroll
import net.rsprox.protocol.session.Session

@Consistent
public class EventMouseScrollDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<EventMouseScroll> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): EventMouseScroll {
        val rotation = buffer.g2s()
        return EventMouseScroll(rotation)
    }
}
