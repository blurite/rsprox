package net.rsprox.protocol.common

import net.rsprot.buffer.JagByteBuf

/** Reads an unsigned byte, treating 0xFF as -1. */
public fun JagByteBuf.g1OrMinusOne(): Int {
    val value = g1()
    return if (value == UNSIGNED_BYTE_SENTINEL) -1 else value
}

/** Reads the high 32 bits followed by the low 32 bits, using [JagByteBuf.g4Alt1] for each. */
public fun JagByteBuf.g8Alt1(): Long {
    return packLong(g4Alt1(), g4Alt1())
}

/** Reads the high 32 bits followed by the low 32 bits, using [JagByteBuf.g4Alt2] for each. */
public fun JagByteBuf.g8Alt2(): Long {
    return packLong(g4Alt2(), g4Alt2())
}

/** Reads the high 32 bits followed by the low 32 bits, using [JagByteBuf.g4Alt3] for each. */
public fun JagByteBuf.g8Alt3(): Long {
    return packLong(g4Alt3(), g4Alt3())
}

private fun packLong(
    high: Int,
    low: Int,
): Long {
    return (high.toLong() shl Int.SIZE_BITS) or Integer.toUnsignedLong(low)
}

private const val UNSIGNED_BYTE_SENTINEL: Int = 0xFF
