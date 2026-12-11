package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.UpdateRebootTimer
import net.rsprox.protocol.session.Session

@Consistent
public class UpdateRebootTimerDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<UpdateRebootTimer> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateRebootTimer {
        val duration = buffer.g2()
        return UpdateRebootTimer(
            duration,
        )
    }
}
