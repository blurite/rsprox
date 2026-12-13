package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.selection

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.rs3.game.outgoing.model.selection.LocSelectAdd

public fun JagByteBuf.writeSelectedLocTransform(message: LocSelectAdd) {
    val extended = message.shapeRotation and 0x80 != 0
    val transform = message.transform
    require(extended == (transform != null)) { "Location transform does not match the shape flag" }
    if (transform == null) return
    val flags = transform.flags
    p1(flags)
    if (flags and 1 != 0) {
        val quaternion = requireNotNull(transform.quaternion)
        require(quaternion.size == 4)
        for (component in quaternion) {
            p2(component)
        }
    }
    writeComponent(flags, 2, transform.translateX)
    writeComponent(flags, 4, transform.translateY)
    writeComponent(flags, 8, transform.translateZ)
    if (flags and 16 != 0) {
        p2(requireNotNull(transform.uniformScale))
    } else {
        writeComponent(flags, 32, transform.scaleX)
        writeComponent(flags, 64, transform.scaleY)
        writeComponent(flags, 128, transform.scaleZ)
    }
}

private fun JagByteBuf.writeComponent(
    flags: Int,
    mask: Int,
    value: Int?,
) {
    if (flags and mask != 0) {
        p2(requireNotNull(value))
    }
}
