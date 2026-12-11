package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.StoreReset
import net.rsprox.protocol.session.Session

@Consistent
public class StoreResetDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<StoreReset> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): StoreReset {
        return StoreReset
    }
}
