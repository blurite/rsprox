package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.varp

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.g8Alt1
import net.rsprox.protocol.rs3.game.outgoing.model.varp.VarpLong
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class VarpLongDecoder : ProxyMessageDecoder<VarpLong> {
    override val prot: ClientProt = GameServerProt.VARP_LONG

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VarpLong {
        val value = buffer.g8Alt1()
        val id = buffer.g2Alt2()
        return VarpLong(
            id,
            value,
        )
    }
}
