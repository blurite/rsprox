package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.StoreServerpermVarcsAck
import net.rsprox.protocol.session.Session

@Consistent
public class StoreServerpermVarcsAckDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<StoreServerpermVarcsAck> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): StoreServerpermVarcsAck {
        return StoreServerpermVarcsAck
    }
}
