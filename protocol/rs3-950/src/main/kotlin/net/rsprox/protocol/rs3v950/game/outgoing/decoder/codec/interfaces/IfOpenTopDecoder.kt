package net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenTop
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenTopDecoder : ProxyMessageDecoder<IfOpenTop> {
    override val prot: ClientProt = GameServerProt.IF_OPENTOP

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenTop {
        val interfaceId = buffer.g2Alt1()
        val xtea0 = buffer.g4()
        val xtea1 = buffer.g4Alt3()
        val xtea2 = buffer.g4()
        val unused = buffer.g1()
        val xtea3 = buffer.g4Alt3()
        return IfOpenTop(
            interfaceId = interfaceId,
            xtea0 = xtea0,
            xtea1 = xtea1,
            xtea2 = xtea2,
            unused = unused,
            xtea3 = xtea3,
        )
    }
}
