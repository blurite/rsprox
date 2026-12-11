package net.rsprox.protocol.rs3v951.game.outgoing.decoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.NpcAnimSpecific
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class NpcAnimSpecificDecoder : ProxyMessageDecoder<NpcAnimSpecific> {
    override val prot: ClientProt = GameServerProt.NPC_ANIM_SPECIFIC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): NpcAnimSpecific {
        val delay = buffer.g1()
        val stationary = buffer.g4Alt3()
        val crawl = buffer.g4Alt3()
        val walk = buffer.g4Alt3()
        val run = buffer.g4Alt3()
        val npc = buffer.g2Alt3()
        return NpcAnimSpecific(
            stationary,
            crawl,
            walk,
            run,
            delay,
            npc,
        )
    }
}
