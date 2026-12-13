package net.rsprox.protocol.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.SetInteractionMode

@Consistent
public class SetInteractionModeEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SetInteractionMode> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetInteractionMode,
    ) {
        buffer.p2(message.worldId)
        buffer.p1(message.tileInteractionMode)
        buffer.p1(message.entityInteractionMode)
    }
}
