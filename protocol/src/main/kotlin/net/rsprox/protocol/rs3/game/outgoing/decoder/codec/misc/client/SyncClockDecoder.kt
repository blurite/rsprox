package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.SyncClock
import net.rsprox.protocol.session.Session

@Consistent
public class SyncClockDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<SyncClock> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SyncClock {
        val serverTime = buffer.g8()
        return SyncClock(
            serverTime,
        )
    }
}
