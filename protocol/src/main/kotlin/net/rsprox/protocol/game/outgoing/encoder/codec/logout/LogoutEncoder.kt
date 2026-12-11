package net.rsprox.protocol.game.outgoing.encoder.codec.logout

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.logout.Logout

@Consistent
public class LogoutEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, Logout> {
    override fun encode(
        buffer: JagByteBuf,
        message: Logout,
    ) {
    }
}
