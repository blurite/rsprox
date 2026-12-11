package net.rsprox.protocol.game.outgoing.encoder.codec.logout

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.logout.LogoutTransfer

@Consistent
public class LogoutTransferEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, LogoutTransfer> {
    override fun encode(
        buffer: JagByteBuf,
        message: LogoutTransfer,
    ) {
        buffer.pjstr(message.host)
        buffer.p2(message.id)
        buffer.p4(message.properties)
    }
}
