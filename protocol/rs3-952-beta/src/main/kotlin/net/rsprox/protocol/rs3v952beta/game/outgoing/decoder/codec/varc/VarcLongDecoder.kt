package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.g8Alt3
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcLong
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class VarcLongDecoder : ProxyMessageDecoder<VarcLong> {
    override val prot: ClientProt = GameServerProt.CLIENT_SETVARC_LONG

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VarcLong {
        val value = buffer.g8Alt3()
        val id = buffer.g2Alt2()
        return VarcLong(
            id,
            value,
        )
    }
}
