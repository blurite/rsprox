package net.rsprox.protocol.rs3.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.WindowStatus

@Consistent
public class WindowStatusEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, WindowStatus> {
    override fun encode(
        buffer: JagByteBuf,
        message: WindowStatus,
    ) {
        buffer.p1(message.mode)
        buffer.p2(message.width)
        buffer.p2(message.height)
        buffer.p1(message.antialias)
    }
}
