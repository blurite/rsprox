package net.rsprox.protocol.game.outgoing.encoder.codec.group

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.group.GroupFull

@Consistent
public class GroupFullEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, GroupFull> {
    override fun encode(
        buffer: JagByteBuf,
        message: GroupFull,
    ) {
        for ((index, update) in message.updates.withIndex()) {
            when (update) {
                is GroupFull.GroupDelete -> {
                    buffer.p1(update.index)
                    buffer.pSmart1or2null(-1)
                }
                is GroupFull.GroupAddChange -> {
                    // The decoded group variable bytes consume the remainder of this payload.
                    require(index == message.updates.lastIndex) { "A group add/change must be the final update" }
                    buffer.p1(update.index)
                    buffer.pSmart1or2null(update.id)
                    buffer.p8(update.uid)
                    buffer.pdata(update.variableData)
                }
            }
        }
    }
}
