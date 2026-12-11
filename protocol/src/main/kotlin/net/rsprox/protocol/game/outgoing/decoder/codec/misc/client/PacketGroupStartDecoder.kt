package net.rsprox.protocol.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.misc.client.PacketGroupStart
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.session.setBytesConsumed
import net.rsprox.protocol.session.setRemainingBytesInPacketGroup

@Consistent
public class PacketGroupStartDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<PacketGroupStart> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): PacketGroupStart {
        val length = buffer.g2s()
        session.setRemainingBytesInPacketGroup(length)
        session.setBytesConsumed(null)
        return PacketGroupStart(length)
    }
}
