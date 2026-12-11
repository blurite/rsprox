package net.rsprox.protocol.rs3.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.EventAppletFocus
import net.rsprox.protocol.toInt

@Consistent
public class EventAppletFocusEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, EventAppletFocus> {
    override fun encode(
        buffer: JagByteBuf,
        message: EventAppletFocus,
    ) {
        buffer.p1(message.inFocus.toInt())
    }
}
