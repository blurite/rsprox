package net.rsprox.protocol

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.Prot
import net.rsprot.protocol.message.IncomingMessage

public interface MessageEncoder<P : Prot, in T : IncomingMessage> {
    public val prot: P

    public fun encode(
        buffer: JagByteBuf,
        message: T,
    )
}

public fun Boolean.toInt(): Int {
    return if (this) 1 else 0
}
