package net.rsprox.protocol.rs3v950beta.game.incoming.decoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.rs3.game.incoming.model.events.MouseMovement

private const val MEDIUM_DELTA_TAG = 0x80
private const val RESERVED_TAG = 0xA0
private const val ABSOLUTE_TAG = 0xC0
private const val EXTENDED_ABSOLUTE_TAG = 0xE0
private const val COMPACT_DELTA_BITS = 6
private const val COMPACT_DELTA_MASK = (1 shl COMPACT_DELTA_BITS) - 1
private const val COMPACT_DELTA_BIAS = 1 shl (COMPACT_DELTA_BITS - 1)
private const val MEDIUM_DELTA_BIAS = 0x80
private const val EXTENDED_TICKS_MASK = 0x1F
private const val POSITION_COMPONENT_MASK = 0xFFFF
private const val UNAVAILABLE_POSITION = Int.MIN_VALUE

internal fun JagByteBuf.readMouseMovements(nativeMouse: Boolean): List<MouseMovement> {
    require(isReadable) { "Mouse movement payload has no records" }
    return buildList {
        while (isReadable) {
            val tag = g1()
            val movement =
                when {
                    tag < MEDIUM_DELTA_TAG -> {
                        val packed = (tag shl Byte.SIZE_BITS) or g1()
                        val elapsedTicks = packed ushr (2 * COMPACT_DELTA_BITS)
                        val deltaX = (packed ushr COMPACT_DELTA_BITS and COMPACT_DELTA_MASK) - COMPACT_DELTA_BIAS
                        val deltaY = (packed and COMPACT_DELTA_MASK) - COMPACT_DELTA_BIAS
                        MouseMovement.Delta(elapsedTicks, deltaX, deltaY, readNativeMouseFlags(nativeMouse))
                    }
                    tag < RESERVED_TAG -> {
                        val elapsedTicks = tag - MEDIUM_DELTA_TAG
                        val deltaX = g1() - MEDIUM_DELTA_BIAS
                        val deltaY = g1() - MEDIUM_DELTA_BIAS
                        MouseMovement.Delta(elapsedTicks, deltaX, deltaY, readNativeMouseFlags(nativeMouse))
                    }
                    tag < ABSOLUTE_TAG -> error("Invalid native mouse movement tag $tag")
                    else -> {
                        val elapsedTicks =
                            if (tag < EXTENDED_ABSOLUTE_TAG) {
                                tag - ABSOLUTE_TAG
                            } else {
                                ((tag and EXTENDED_TICKS_MASK) shl Byte.SIZE_BITS) or g1()
                            }
                        val packedPosition = g4()
                        val x =
                            if (packedPosition == UNAVAILABLE_POSITION) {
                                -1
                            } else {
                                packedPosition and POSITION_COMPONENT_MASK
                            }
                        val y =
                            if (packedPosition == UNAVAILABLE_POSITION) {
                                -1
                            } else {
                                packedPosition ushr Short.SIZE_BITS
                            }
                        MouseMovement.Absolute(elapsedTicks, x, y, readNativeMouseFlags(nativeMouse))
                    }
                }
            add(movement)
        }
    }
}

private fun JagByteBuf.readNativeMouseFlags(nativeMouse: Boolean): Int? {
    return if (nativeMouse) g1() else null
}
