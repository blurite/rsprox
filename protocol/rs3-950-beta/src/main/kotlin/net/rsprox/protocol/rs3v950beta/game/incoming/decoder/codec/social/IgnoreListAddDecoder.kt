package net.rsprox.protocol.rs3v950beta.game.incoming.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.social.IgnoreListAdd
import net.rsprox.protocol.session.Session

@Consistent
internal class IgnoreListAddDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<IgnoreListAdd> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IgnoreListAdd {
        val name = buffer.gStringCp1252()
        val temporary = buffer.g1()
        return IgnoreListAdd(
            name,
            temporary,
        )
    }
}
