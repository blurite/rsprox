package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.LastLoginInfo

@Consistent
public class LastLoginInfoEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, LastLoginInfo> {
    override fun encode(
        buffer: JagByteBuf,
        message: LastLoginInfo,
    ) {
        buffer.p4(message.lastLogin)
    }
}
