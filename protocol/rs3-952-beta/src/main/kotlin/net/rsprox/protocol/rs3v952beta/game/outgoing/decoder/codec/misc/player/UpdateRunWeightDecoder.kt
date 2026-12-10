package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.UpdateRunWeight
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class UpdateRunWeightDecoder : ProxyMessageDecoder<UpdateRunWeight> {
    override val prot: ClientProt = GameServerProt.UPDATE_RUNWEIGHT

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateRunWeight {
        val weight = buffer.g2s()
        return UpdateRunWeight(weight)
    }
}
