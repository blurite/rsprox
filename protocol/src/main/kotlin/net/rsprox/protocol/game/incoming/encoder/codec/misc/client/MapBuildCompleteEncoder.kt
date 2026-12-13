package net.rsprox.protocol.game.incoming.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.client.MapBuildComplete

@Consistent
public class MapBuildCompleteEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, MapBuildComplete> {
    override fun encode(
        buffer: JagByteBuf,
        message: MapBuildComplete,
    ) {
    }
}
