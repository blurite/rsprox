package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.inv

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.rs3.game.outgoing.model.inv.util.VarObj

private const val EXTENDED_QUANTITY = 0xFF

internal fun JagByteBuf.writeInventoryQuantity(quantity: Int) {
    if (quantity in 0..<EXTENDED_QUANTITY) {
        p1(quantity)
    } else {
        p1(EXTENDED_QUANTITY)
        p4(quantity)
    }
}

internal fun JagByteBuf.writeInventoryVarObj(variables: List<VarObj>) {
    require(variables.size <= UByte.MAX_VALUE.toInt()) { "Too many item variables" }
    p1(variables.size)
    for (variable in variables) {
        p2(variable.varId)
        p4(variable.value)
    }
}
