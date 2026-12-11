package net.rsprox.protocol.game.incoming.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.misc.client.DetectModifiedClient
import net.rsprox.protocol.session.Session

@Consistent
public class DetectModifiedClientDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<DetectModifiedClient> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): DetectModifiedClient {
        val code = buffer.g4()
        return DetectModifiedClient(code)
    }
}
