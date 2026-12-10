package net.rsprox.protocol.rs3v950beta.game.incoming.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.social.IgnoreListDel
import net.rsprox.protocol.rs3v950beta.buffer.readNativeString
import net.rsprox.protocol.session.Session

@Consistent
internal class IgnoreListDelDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<IgnoreListDel> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IgnoreListDel {
        val name = buffer.readNativeString()
        return IgnoreListDel(
            name,
        )
    }
}
