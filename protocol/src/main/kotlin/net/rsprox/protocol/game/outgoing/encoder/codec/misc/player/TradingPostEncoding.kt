package net.rsprox.protocol.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.toInt

internal fun JagByteBuf.writeTradingPostHeader(
    age: Long,
    obj: Int,
    status: Boolean,
    size: Int,
) {
    require(size <= UShort.MAX_VALUE.toInt()) { "Too many trading post offers" }
    p1(1)
    p8(age)
    p2(obj)
    p1(status.toInt())
    p2(size)
}

internal fun JagByteBuf.writeTradingPostOffer(
    name: String,
    previousName: String,
    world: Int,
    time: Long,
) {
    pjstr(name)
    pjstr(previousName)
    p2(world)
    p8(time)
}
