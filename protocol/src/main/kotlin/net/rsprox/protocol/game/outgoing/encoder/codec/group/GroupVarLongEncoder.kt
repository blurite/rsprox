package net.rsprox.protocol.game.outgoing.encoder.codec.group

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.group.GroupVarLong

@Consistent
public class GroupVarLongEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, GroupVarLong> {
    override fun encode(
        buffer: JagByteBuf,
        message: GroupVarLong,
    ) {
        buffer.writeGroupVarHeader(message.update)
        buffer.p8(message.update.variable.value)
    }
}
