package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.rs3.buffer.pStringCp1252

internal fun JagByteBuf.pNameWithAlias(
    name: String,
    aliasFlag: Int,
    alias: String?,
) {
    pStringCp1252(name)
    p1(aliasFlag)
    if (aliasFlag == 1) {
        pStringCp1252(requireNotNull(alias))
    }
}
