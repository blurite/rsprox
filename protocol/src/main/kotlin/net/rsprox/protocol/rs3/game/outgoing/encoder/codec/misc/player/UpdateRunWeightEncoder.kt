package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.UpdateRunWeight

@Consistent
public class UpdateRunWeightEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateRunWeight> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateRunWeight,
    ) {
        buffer.p2(message.weight)
    }
}
