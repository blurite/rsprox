package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocPrefetch
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class LocPrefetchDecoder : ProxyMessageDecoder<LocPrefetch> {
    override val prot: ClientProt = GameServerProt.LOC_PREFETCH

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): LocPrefetch {
        val id = buffer.g4()
        val shape = buffer.g1()
        return LocPrefetch(id, shape)
    }
}
