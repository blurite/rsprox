package net.rsprox.proxy.binary

import net.rsprot.protocol.Prot
import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.protocol.GamePacketEncoder

internal inline fun <reified C : Prot, reified S : Prot> recordingEncoder(
    crossinline client: (C, IncomingMessage) -> ByteArray,
    crossinline server: (S, IncomingMessage) -> ByteArray,
): GamePacketEncoder {
    return object : GamePacketEncoder {
        override fun encode(
            prot: Prot,
            message: IncomingMessage,
        ): ByteArray {
            return when (prot) {
                is C -> client(prot, message)
                is S -> server(prot, message)
                else -> error("Packet $prot does not belong to this encoder's revision")
            }
        }
    }
}
