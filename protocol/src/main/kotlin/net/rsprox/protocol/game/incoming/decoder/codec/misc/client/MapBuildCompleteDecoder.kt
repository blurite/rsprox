package net.rsprox.protocol.game.incoming.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.misc.client.MapBuildComplete
import net.rsprox.protocol.session.Session

@Consistent
public class MapBuildCompleteDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<MapBuildComplete> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): MapBuildComplete {
        return MapBuildComplete
    }
}
