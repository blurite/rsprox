package net.rsprox.protocol.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.HideLocOps

@Consistent
public class HideLocOpsEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, HideLocOps> {
    override fun encode(
        buffer: JagByteBuf,
        message: HideLocOps,
    ) {
        buffer.pboolean(message.hidden)
    }
}
