package net.rsprox.protocol.rs3v952beta.game.incoming.decoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.WorldListFetch
import net.rsprox.protocol.session.Session

@Consistent
internal class WorldListFetchDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<WorldListFetch> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): WorldListFetch {
        val crc = buffer.g4()
        return WorldListFetch(
            crc,
        )
    }
}
