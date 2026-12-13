package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.SyncClock

@Consistent
public class SyncClockEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SyncClock> {
    override fun encode(
        buffer: JagByteBuf,
        message: SyncClock,
    ) {
        buffer.p8(message.serverTime)
    }
}
