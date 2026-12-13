package net.rsprox.protocol.game.outgoing.encoder.codec.inv

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvPartial

@Consistent
public class UpdateInvPartialEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateInvPartial> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateInvPartial,
    ) {
        buffer.p4(message.combinedId.combinedId)
        buffer.p2(message.inventoryId)
        for (obj in message.objs) {
            buffer.pSmart1or2(obj.slot)
            buffer.p2(obj.id + 1)
            if (obj.id == -1) continue
            val extended = obj.count !in 0..<0xFF
            buffer.p1(if (extended) 0xFF else obj.count)
            if (extended) buffer.p4(obj.count)
        }
    }
}
