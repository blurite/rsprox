package net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.MoveMinimapClick

public fun JagByteBuf.writeMinimapClickTail(message: MoveMinimapClick) {
    p1(message.minimapWidth)
    p1(message.minimapHeight)
    p2(message.cameraAngleY)
    // The native packet includes these fixed checkpoints between the fields.
    p1(57)
    p1(0)
    p1(0)
    p1(89)
    p2(message.fineX)
    p2(message.fineZ)
    p1(63)
}
