package net.rsprox.protocol.game.outgoing.encoder.codec.group

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.game.outgoing.model.group.util.GroupVarUpdate

internal fun JagByteBuf.writeGroupVarHeader(update: GroupVarUpdate<*>) {
    p1(update.index)
    p4(update.packedGroupVar)
}
