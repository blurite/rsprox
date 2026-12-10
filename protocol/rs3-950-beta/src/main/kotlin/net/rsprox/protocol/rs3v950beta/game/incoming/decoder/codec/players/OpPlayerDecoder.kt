package net.rsprox.protocol.rs3v950beta.game.incoming.decoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.players.OpPlayer
import net.rsprox.protocol.session.Session

internal class OpPlayerDecoder(
    override val prot: ClientProt,
    private val op: Int,
) : ProxyMessageDecoder<OpPlayer> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): OpPlayer {
        val controlKey = buffer.g1Alt2() and 1 != 0
        val index = buffer.g2()
        return OpPlayer(
            index,
            op,
            controlKey,
        )
    }
}
