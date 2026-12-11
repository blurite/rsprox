package net.rsprox.protocol.game.outgoing.decoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateRunEnergyV2
import net.rsprox.protocol.session.Session

@Consistent
public class UpdateRunEnergyV2Decoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<UpdateRunEnergyV2> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateRunEnergyV2 {
        val energy = buffer.g2()
        return UpdateRunEnergyV2(
            energy,
        )
    }
}
