package net.rsprox.protocol.rs3.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.rs3.game.incoming.model.events.MouseMovement

private const val COMPACT_TICKS_LIMIT = 7
private const val SHORT_TICKS_LIMIT = 31
private const val LONG_TICKS_LIMIT = 8191
private const val COMPACT_DELTA_BITS = 6
private const val COMPACT_DELTA_BIAS = 1 shl (COMPACT_DELTA_BITS - 1)
private const val MEDIUM_DELTA_BIAS = 128
private const val MEDIUM_DELTA_TAG = 0x80
private const val ABSOLUTE_TAG = 0xC0
private const val LONG_ABSOLUTE_TAG = 0xE000
private const val UNAVAILABLE_POSITION = Int.MIN_VALUE

internal fun JagByteBuf.writeMouseMovements(
    movements: List<MouseMovement>,
    nativeMouse: Boolean,
) {
    require(movements.isNotEmpty()) { "Mouse movement payload has no records" }
    for (movement in movements) {
        when (movement) {
            is MouseMovement.Delta -> writeDelta(movement)
            is MouseMovement.Absolute -> writeAbsolute(movement)
        }
        val flags = movement.nativeFlags
        if (nativeMouse) {
            require(flags != null && flags in 0..UByte.MAX_VALUE.toInt()) { "Missing or invalid native mouse flags" }
            p1(flags)
        } else {
            require(flags == null) { "Standard mouse movement does not carry native flags" }
        }
    }
}

private fun JagByteBuf.writeDelta(movement: MouseMovement.Delta) {
    val (ticks, dx, dy) = movement
    require(ticks in 0..SHORT_TICKS_LIMIT && dx in -128..127 && dy in -128..127) { "Mouse delta is out of range" }
    if (ticks <= COMPACT_TICKS_LIMIT && dx in -32..31 && dy in -32..31) {
        p2(
            (ticks shl (2 * COMPACT_DELTA_BITS)) or
                ((dx + COMPACT_DELTA_BIAS) shl COMPACT_DELTA_BITS) or
                (dy + COMPACT_DELTA_BIAS),
        )
    } else {
        p1(MEDIUM_DELTA_TAG or ticks)
        p1(dx + MEDIUM_DELTA_BIAS)
        p1(dy + MEDIUM_DELTA_BIAS)
    }
}

private fun JagByteBuf.writeAbsolute(movement: MouseMovement.Absolute) {
    val (ticks, x, y) = movement
    require(ticks in 0..LONG_TICKS_LIMIT) { "Mouse movement time is out of range" }
    if (ticks <= SHORT_TICKS_LIMIT) {
        p1(ABSOLUTE_TAG or ticks)
    } else {
        p2(LONG_ABSOLUTE_TAG or ticks)
    }
    if (x == -1 && y == -1) {
        p4(UNAVAILABLE_POSITION)
    } else {
        require(x in 0..UShort.MAX_VALUE.toInt() && y in 0..UShort.MAX_VALUE.toInt()) {
            "Mouse position is out of range"
        }
        val packed = (y shl Short.SIZE_BITS) or x
        require(packed != UNAVAILABLE_POSITION) { "Mouse position matches the unavailable sentinel" }
        p4(packed)
    }
}
