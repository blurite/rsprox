package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.inv

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.rs3.game.outgoing.model.inv.util.VarObj

public const val INVENTORY_VAR_OBJ_FLAG: Int = 0x02
private const val EXTENDED_QUANTITY: Int = 0xFF

public fun JagByteBuf.readInventoryQuantity(): Int {
    val quantity = g1()
    return if (quantity == EXTENDED_QUANTITY) g4() else quantity
}

public fun JagByteBuf.readInventoryVarObj(): List<VarObj> {
    val count = g1()
    return List(count) {
        val id = g2()
        val value = g4()
        VarObj(id, value)
    }
}
