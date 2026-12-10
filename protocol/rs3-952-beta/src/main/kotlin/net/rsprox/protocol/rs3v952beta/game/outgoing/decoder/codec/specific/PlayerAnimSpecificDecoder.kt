package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.PlayerAnimSpecific
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class PlayerAnimSpecificDecoder : ProxyMessageDecoder<PlayerAnimSpecific> {
    override val prot: ClientProt = GameServerProt.PLAYER_ANIM_SPECIFIC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): PlayerAnimSpecific {
        val delay = buffer.g1Alt3()
        val stationary = buffer.g4Alt3()
        val crawl = buffer.g4Alt3()
        val walk = buffer.g4Alt3()
        val run = buffer.g4Alt3()
        return PlayerAnimSpecific(
            delay,
            stationary,
            crawl,
            walk,
            run,
        )
    }
}
