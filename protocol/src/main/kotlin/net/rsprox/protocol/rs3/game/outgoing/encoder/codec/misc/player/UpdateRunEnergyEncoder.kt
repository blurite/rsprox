package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.UpdateRunEnergy

@Consistent
public class UpdateRunEnergyEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateRunEnergy> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateRunEnergy,
    ) {
        buffer.p1(message.energy)
    }
}
