package net.rsprox.protocol

import net.rsprot.protocol.Prot
import net.rsprot.protocol.message.IncomingMessage

public interface GamePacketEncoder {
    /** Encodes the payload of a game packet from this encoder's protocol revision. */
    public fun encode(
        prot: Prot,
        message: IncomingMessage,
    ): ByteArray
}
