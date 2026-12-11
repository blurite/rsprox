package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.inv

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.inv.INVENTORY_VAR_OBJ_FLAG
import net.rsprox.protocol.rs3.game.outgoing.model.inv.UpdateInvFull

@Consistent
public class UpdateInvFullEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateInvFull> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateInvFull,
    ) {
        buffer.p2(message.inventoryId)
        buffer.p1(message.flags)
        buffer.p2(message.objs.size)
        for (obj in message.objs) {
            buffer.p3(obj.id + 1)
            buffer.writeInventoryQuantity(obj.count)
            if (message.flags and INVENTORY_VAR_OBJ_FLAG != 0) {
                buffer.writeInventoryVarObj(obj.varObjs)
            } else {
                require(obj.varObjs.isEmpty()) { "Inventory packet is missing its VarObj flag" }
            }
        }
    }
}
