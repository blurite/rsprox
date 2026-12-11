package net.rsprox.protocol.game.outgoing.decoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateRunWeight
import net.rsprox.protocol.session.Session

@Consistent
public class UpdateRunWeightDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<UpdateRunWeight> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateRunWeight {
        val runweight = buffer.g2s()
        return UpdateRunWeight(
            runweight,
        )
    }
}
