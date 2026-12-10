package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.PlayerAnimSpecific
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class PlayerAnimSpecificDecoder : ProxyMessageDecoder<PlayerAnimSpecific> {
    override val prot: ClientProt = GameServerProt.PLAYER_ANIM_SPECIFIC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): PlayerAnimSpecific {
        val stationary = buffer.g4()
        val crawl = buffer.g4()
        val walk = buffer.g4()
        val run = buffer.g4()
        val delay = buffer.g1Alt2()
        return PlayerAnimSpecific(
            delay,
            stationary,
            crawl,
            walk,
            run,
        )
    }
}
