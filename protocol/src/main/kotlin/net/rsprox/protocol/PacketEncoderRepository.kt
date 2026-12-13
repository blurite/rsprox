package net.rsprox.protocol

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.Prot
import net.rsprot.protocol.message.IncomingMessage

public class PacketEncoderRepository<P : Prot> {
    private val writers = mutableMapOf<P, (JagByteBuf, IncomingMessage) -> Unit>()

    public inline fun <reified T : IncomingMessage> bind(encoder: MessageEncoder<P, T>) {
        val prot = encoder.prot
        val write: (JagByteBuf, IncomingMessage) -> Unit = { buffer, message ->
            require(
                message is T,
            ) { "$prot expects ${T::class.simpleName}, received ${message::class.simpleName}" }
            encoder.encode(buffer, message)
        }
        bind(prot, write)
    }

    @PublishedApi
    internal fun bind(
        prot: P,
        write: (JagByteBuf, IncomingMessage) -> Unit,
    ) {
        check(writers.putIfAbsent(prot, write) == null) { "Duplicate writer for $prot" }
    }

    public fun supports(prot: P): Boolean {
        return prot in writers
    }

    public fun encode(
        prot: P,
        message: IncomingMessage,
    ): ByteArray {
        val write = writers[prot] ?: throw UnsupportedOperationException("No recording encoder for $prot")
        return encodePayload(prot) { buffer -> write(buffer, message) }
    }
}

public inline fun encodePayload(
    prot: Prot,
    write: (JagByteBuf) -> Unit,
): ByteArray {
    val buffer = Unpooled.buffer()
    try {
        write(JagByteBuf(buffer))
        val size = buffer.readableBytes()
        val validSize =
            when (prot.size) {
                Prot.VAR_BYTE -> size <= UByte.MAX_VALUE.toInt()
                Prot.VAR_SHORT -> size <= UShort.MAX_VALUE.toInt()
                else -> size == prot.size
            }
        require(validSize) { "$prot payload has $size bytes, expected size ${prot.size}" }
        return ByteArray(size).also(buffer::readBytes)
    } finally {
        buffer.release()
    }
}
