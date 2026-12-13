package net.rsprox.protocol.rs3.buffer

import net.rsprot.buffer.JagByteBuf

public fun JagByteBuf.pStringCp1252(
    value: String,
    versioned: Boolean = false,
) {
    require('\u0000' !in value) { "RS3 strings cannot contain a NUL character" }
    if (versioned) {
        p1(0)
    }
    pjstr(value)
}
