package net.rsprox.protocol.rs3.common

import net.rsprot.buffer.JagByteBuf

/** Sign-extends after byte negation, so 0x80 decodes to -128. */
public fun JagByteBuf.g1sAlt2Wrapped(): Int {
    return g1Alt2().toByte().toInt()
}
