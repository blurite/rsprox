package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.Js5Reload
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class Js5ReloadDecoder : ProxyMessageDecoder<Js5Reload> {
    override val prot: ClientProt = GameServerProt.JS5_RELOAD

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): Js5Reload {
        return Js5Reload
    }
}
