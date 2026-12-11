package net.rsprox.protocol.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.misc.client.PacketGroupEnd
import net.rsprox.protocol.session.Session

@Consistent
public class PacketGroupEndDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<PacketGroupEnd> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): PacketGroupEnd {
        return PacketGroupEnd(buffer.g2())
    }
}
