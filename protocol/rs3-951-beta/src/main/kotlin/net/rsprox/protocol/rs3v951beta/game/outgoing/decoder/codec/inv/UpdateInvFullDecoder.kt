package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.inv

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.inv.INVENTORY_VAR_OBJ_FLAG
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.inv.readInventoryQuantity
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.inv.readInventoryVarObj
import net.rsprox.protocol.rs3.game.outgoing.model.inv.UpdateInvFull
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class UpdateInvFullDecoder : ProxyMessageDecoder<UpdateInvFull> {
    override val prot: ClientProt = GameServerProt.UPDATE_INV_FULL

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateInvFull {
        val inventoryId = buffer.g2()
        val flags = buffer.g1()
        val hasItemVariables = flags and INVENTORY_VAR_OBJ_FLAG != 0
        val slotCount = buffer.g2()
        val objs =
            buildList {
                repeat(slotCount) {
                    val rawObjId = buffer.g3()
                    val amount = buffer.readInventoryQuantity()
                    val vars = if (hasItemVariables) buffer.readInventoryVarObj() else emptyList()
                    add(UpdateInvFull.Obj(rawObjId - 1, amount, vars))
                }
            }
        return UpdateInvFull(
            inventoryId,
            flags,
            objs,
        )
    }
}
