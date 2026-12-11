package net.rsprox.protocol.game.incoming.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.social.IgnoreListAdd
import net.rsprox.protocol.session.Session

@Consistent
public class IgnoreListAddDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<IgnoreListAdd> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IgnoreListAdd {
        val name = buffer.gjstr()
        return IgnoreListAdd(name)
    }
}
