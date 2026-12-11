package net.rsprox.protocol.game.outgoing.encoder.codec.group

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.group.GroupVar
import net.rsprox.protocol.game.outgoing.model.group.util.GroupVariable

@Consistent
public class GroupVarEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, GroupVar> {
    override fun encode(
        buffer: JagByteBuf,
        message: GroupVar,
    ) {
        for (update in message.updates) {
            buffer.writeGroupVarHeader(update)
            when (val variable = update.variable) {
                is GroupVariable.IntGroupVariable -> buffer.p4(variable.value)
                is GroupVariable.LongGroupVariable -> buffer.p8(variable.value)
                is GroupVariable.StringGroupVariable -> buffer.pjstr(variable.value)
                is GroupVariable.UnknownGroupVariable -> throw UnsupportedOperationException(
                    "Unknown variable type ${variable.baseVarType}",
                )
            }
        }
    }
}
