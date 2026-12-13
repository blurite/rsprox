package net.rsprox.protocol.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.game.incoming.model.events.util.MouseMovements.MousePosChange

internal fun JagByteBuf.writeMouseMovement(movement: MousePosChange) {
    val time = movement.timeDelta
    val x = movement.x
    val y = movement.y
    if (movement.delta) {
        if (time < 8 && x in -32..31 && y in -32..31) {
            p2((time shl 12) or ((x + 32) shl 6) or (y + 32))
        } else {
            require(time < 128 && x in -128..127 && y in -128..127) { "Mouse delta does not fit the packet layout" }
            p1(0x80 or time)
            p1(x + 128)
            p1(y + 128)
        }
    } else {
        when (time) {
            in 0..31 -> p1(0xC0 or time)
            in 32..8191 -> p2(0xE000 or time)
            else -> throw IllegalArgumentException("Mouse movement time exceeds 13 bits")
        }
        val packed = if (x == -1 && y == -1) Int.MIN_VALUE else ((y and 0xFFFF) shl 16) or (x and 0xFFFF)
        p4(packed)
    }
}
