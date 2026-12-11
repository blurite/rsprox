package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.inv

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.inv.INVENTORY_VAR_OBJ_FLAG
import net.rsprox.protocol.rs3.game.outgoing.model.inv.UpdateInvPartial

@Consistent
public class UpdateInvPartialEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateInvPartial> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateInvPartial,
    ) {
        buffer.p2(message.inventoryId)
        buffer.p1(message.flags)
        for (obj in message.objs) {
            buffer.pSmart1or2(obj.slot)
            buffer.p3(obj.id + 1)
            if (obj.id == -1) {
                require(obj.count == 0 && obj.varObjs.isEmpty()) { "An empty slot cannot hold data" }
                continue
            }
            buffer.writeInventoryQuantity(obj.count)
            if (message.flags and INVENTORY_VAR_OBJ_FLAG != 0) {
                buffer.writeInventoryVarObj(obj.varObjs)
            } else {
                require(obj.varObjs.isEmpty()) { "Inventory packet is missing its VarObj flag" }
            }
        }
    }
}
