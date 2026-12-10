package net.rsprox.protocol.common

import net.rsprot.buffer.JagByteBuf

/** Reads an unsigned byte, treating 0xFF as -1. */
public fun JagByteBuf.g1OrMinusOne(): Int {
    val value = g1()
    return if (value == UNSIGNED_BYTE_SENTINEL) -1 else value
}

private const val UNSIGNED_BYTE_SENTINEL: Int = 0xFF
