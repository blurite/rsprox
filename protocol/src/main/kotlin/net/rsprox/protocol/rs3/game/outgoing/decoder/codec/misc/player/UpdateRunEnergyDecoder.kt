package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.UpdateRunEnergy
import net.rsprox.protocol.session.Session

@Consistent
public class UpdateRunEnergyDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<UpdateRunEnergy> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateRunEnergy {
        val energy = buffer.g1()
        return UpdateRunEnergy(energy)
    }
}
