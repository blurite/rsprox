package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.HintArrow

public fun JagByteBuf.writeHintArrowPayload(message: HintArrow) {
    when (val payload = message.payload) {
        is HintArrow.Clear -> {
            require(message.kind == 0 && payload.reserved.size == 13)
            writeReservedBytes(payload.reserved, offset = 0, length = 13)
        }
        is HintArrow.Actor -> {
            require((message.kind == 1 || message.kind == 10) && payload.reserved.size == 4)
            p1(payload.sprite)
            p2(payload.index)
            p2(payload.parameter)
            writeReservedBytes(payload.reserved, offset = 0, length = 4)
            p4(payload.parameter32)
        }
        is HintArrow.Location -> {
            require(message.kind in 2..7)
            p1(payload.sprite)
            p1(payload.level)
            p2(payload.x)
            p2(payload.z)
            p1(payload.height)
            p2(payload.range)
            p4(payload.parameter32)
        }
        is HintArrow.Other -> {
            require(message.kind in 8..31 && message.kind != 10 && payload.reserved.size == 8)
            p1(payload.sprite)
            p4(payload.parameter32)
            writeReservedBytes(payload.reserved, offset = 0, length = 8)
        }
    }
}
