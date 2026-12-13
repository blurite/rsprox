package net.rsprox.protocol.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.PacketGroupStart

@Consistent
public class PacketGroupStartEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, PacketGroupStart> {
    override fun encode(
        buffer: JagByteBuf,
        message: PacketGroupStart,
    ) {
        buffer.p2(message.length)
    }
}
