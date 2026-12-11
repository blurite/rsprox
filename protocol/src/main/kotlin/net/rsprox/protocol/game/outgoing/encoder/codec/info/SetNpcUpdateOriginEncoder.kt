package net.rsprox.protocol.game.outgoing.encoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.SetNpcUpdateOrigin

@Consistent
public class SetNpcUpdateOriginEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SetNpcUpdateOrigin> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetNpcUpdateOrigin,
    ) {
        buffer.p1(message.originX)
        buffer.p1(message.originZ)
    }
}
