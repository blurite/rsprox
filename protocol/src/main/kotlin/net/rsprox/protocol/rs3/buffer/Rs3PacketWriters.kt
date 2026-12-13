package net.rsprox.protocol.rs3.buffer

import net.rsprot.buffer.JagByteBuf

public fun JagByteBuf.pVarIntLE(value: Int) {
    var remaining = value
    while (remaining and 0x7F.inv() != 0) {
        p1((remaining and 0x7F) or 0x80)
        remaining = remaining ushr 7
    }
    p1(remaining)
}

public fun JagByteBuf.writeReservedBytes(
    bytes: List<Int>,
    offset: Int,
    length: Int,
) {
    for (index in offset..<offset + length) {
        val value = bytes[index]
        require(value in 0..UByte.MAX_VALUE.toInt()) { "Reserved byte is out of range" }
        p1(value)
    }
}
