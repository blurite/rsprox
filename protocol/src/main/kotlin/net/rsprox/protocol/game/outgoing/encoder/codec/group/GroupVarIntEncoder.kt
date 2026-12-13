package net.rsprox.protocol.game.outgoing.encoder.codec.group

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.group.GroupVarInt

@Consistent
public class GroupVarIntEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, GroupVarInt> {
    override fun encode(
        buffer: JagByteBuf,
        message: GroupVarInt,
    ) {
        buffer.writeGroupVarHeader(message.update)
        buffer.p4(message.update.variable.value)
    }
}
