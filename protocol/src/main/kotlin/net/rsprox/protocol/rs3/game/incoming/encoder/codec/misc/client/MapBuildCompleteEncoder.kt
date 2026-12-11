package net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.client.MapBuildComplete

@Consistent
public class MapBuildCompleteEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, MapBuildComplete> {
    override fun encode(
        buffer: JagByteBuf,
        message: MapBuildComplete,
    ) {
        buffer.p4(message.buildDurationMillis)
    }
}
