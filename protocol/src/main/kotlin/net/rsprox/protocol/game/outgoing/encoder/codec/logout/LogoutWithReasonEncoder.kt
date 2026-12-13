package net.rsprox.protocol.game.outgoing.encoder.codec.logout

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.logout.LogoutWithReason

@Consistent
public class LogoutWithReasonEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, LogoutWithReason> {
    override fun encode(
        buffer: JagByteBuf,
        message: LogoutWithReason,
    ) {
        buffer.p1(message.reason)
    }
}
