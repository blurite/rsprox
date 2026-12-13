package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.UpdateRebootTimer

@Consistent
public class UpdateRebootTimerEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateRebootTimer> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateRebootTimer,
    ) {
        buffer.p2(message.duration)
    }
}
