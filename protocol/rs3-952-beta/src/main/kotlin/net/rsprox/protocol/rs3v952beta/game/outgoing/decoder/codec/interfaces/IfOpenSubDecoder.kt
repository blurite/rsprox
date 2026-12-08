package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSub
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubDecoder : ProxyMessageDecoder<IfOpenSub> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSub {
        // The native handler skips these fixed spans; preserve bytes without inventing XTEA transforms.
        val componentHash = buffer.g4Alt2().toLong() and 0xFFFF_FFFFL
        val reserved = List(16) { buffer.g1() }
        val childId = buffer.g2()
        val layer = buffer.g1Alt1()
        return IfOpenSub(componentHash, childId, layer, reserved = reserved)
    }
}
