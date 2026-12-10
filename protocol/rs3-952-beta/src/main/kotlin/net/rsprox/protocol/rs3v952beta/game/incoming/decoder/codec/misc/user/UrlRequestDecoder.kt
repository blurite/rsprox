package net.rsprox.protocol.rs3v952beta.game.incoming.decoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.UrlRequest
import net.rsprox.protocol.rs3v952beta.buffer.readNativeString
import net.rsprox.protocol.session.Session

@Consistent
internal class UrlRequestDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<UrlRequest> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UrlRequest {
        val url = buffer.readNativeString()
        val target = buffer.readNativeString()
        val tracking = buffer.readNativeString()
        val flags = buffer.g1()
        return UrlRequest(
            url = url,
            target = target,
            tracking = tracking,
            flags = flags,
        )
    }
}
