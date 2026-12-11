package net.rsprox.protocol.game.outgoing.encoder.codec.worldentity

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.worldentity.ClearEntities

@Consistent
public class ClearEntitiesEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ClearEntities> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClearEntities,
    ) {
    }
}
