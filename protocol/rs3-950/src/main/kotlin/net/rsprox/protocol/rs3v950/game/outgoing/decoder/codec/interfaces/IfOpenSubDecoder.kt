package net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedId
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSub
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubDecoder : ProxyMessageDecoder<IfOpenSub> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSub {
        val destinationCombinedId = buffer.gCombinedId()
        val xtea0 = buffer.g4Alt2()
        val xtea1 = buffer.g4Alt3()
        val xtea2 = buffer.g4Alt3()
        val childId = buffer.g2Alt3()
        val layer = buffer.g1Alt3()
        val xtea3 = buffer.g4Alt2()
        return IfOpenSub(
            destinationCombinedId = destinationCombinedId,
            childId = childId,
            layer = layer,
            xtea0 = xtea0,
            xtea1 = xtea1,
            xtea2 = xtea2,
            xtea3 = xtea3,
        )
    }
}
