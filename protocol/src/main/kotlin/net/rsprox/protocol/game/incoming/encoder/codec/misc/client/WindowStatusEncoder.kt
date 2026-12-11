package net.rsprox.protocol.game.incoming.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.client.WindowStatus

@Consistent
public class WindowStatusEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, WindowStatus> {
    override fun encode(
        buffer: JagByteBuf,
        message: WindowStatus,
    ) {
        buffer.p1(message.windowMode)
        buffer.p2(message.frameWidth)
        buffer.p2(message.frameHeight)
    }
}
