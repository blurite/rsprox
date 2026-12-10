package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.inv

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.inv.INVENTORY_VAR_OBJ_FLAG
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.inv.readInventoryQuantity
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.inv.readInventoryVarObj
import net.rsprox.protocol.rs3.game.outgoing.model.inv.UpdateInvPartial
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class UpdateInvPartialDecoder : ProxyMessageDecoder<UpdateInvPartial> {
    override val prot: ClientProt = GameServerProt.UPDATE_INV_PARTIAL

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateInvPartial {
        val inventoryId = buffer.g2()
        val flags = buffer.g1()
        val hasItemVariables = flags and INVENTORY_VAR_OBJ_FLAG != 0
        val objs =
            buildList {
                while (buffer.isReadable) {
                    val slot = buffer.gSmart1or2()
                    val rawObjId = buffer.g3()
                    if (rawObjId == 0) {
                        add(UpdateInvPartial.IndexedObj(slot, -1, 0, emptyList()))
                        continue
                    }
                    val amount = buffer.readInventoryQuantity()
                    val vars = if (hasItemVariables) buffer.readInventoryVarObj() else emptyList()
                    add(UpdateInvPartial.IndexedObj(slot, rawObjId - 1, amount, vars))
                }
            }
        return UpdateInvPartial(
            inventoryId,
            flags,
            objs,
        )
    }
}
