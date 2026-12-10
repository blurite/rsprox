package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetHttpImage
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetHttpImageDecoder : ProxyMessageDecoder<IfSetHttpImage> {
    override val prot: ClientProt = GameServerProt.IF_SET_HTTP_IMAGE

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetHttpImage {
        val imageId = buffer.g4Alt1()
        val combinedId = buffer.gCombinedIdAlt2()
        return IfSetHttpImage(
            combinedId,
            imageId,
        )
    }
}
