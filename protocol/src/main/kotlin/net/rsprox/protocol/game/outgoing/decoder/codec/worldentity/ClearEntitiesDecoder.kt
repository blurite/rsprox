package net.rsprox.protocol.game.outgoing.decoder.codec.worldentity

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.worldentity.ClearEntities
import net.rsprox.protocol.session.Session

@Consistent
public class ClearEntitiesDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ClearEntities> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ClearEntities {
        return ClearEntities
    }
}
