package net.rsprox.protocol.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateRunEnergyV2

@Consistent
public class UpdateRunEnergyV2Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateRunEnergyV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateRunEnergyV2,
    ) {
        buffer.p2(message.runenergy)
    }
}
