package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public class ZonePayloadEncoders {
    private val writers = mutableMapOf<Int, (JagByteBuf, IncomingServerGameMessage) -> Unit>()

    public inline fun <reified T : IncomingServerGameMessage> bind(
        selector: Int,
        encoder: MessageEncoder<out ServerProt, T>,
    ) {
        bind(selector) { buffer, packet ->
            require(packet is T) { "Zone selector $selector expects ${T::class.simpleName}" }
            encoder.encode(buffer, packet)
        }
    }

    @PublishedApi
    internal fun bind(
        selector: Int,
        writer: (JagByteBuf, IncomingServerGameMessage) -> Unit,
    ) {
        check(writers.putIfAbsent(selector, writer) == null) { "Duplicate enclosed zone selector $selector" }
    }

    public fun encode(
        buffer: JagByteBuf,
        selector: Int,
        packet: IncomingServerGameMessage,
    ) {
        val writer = requireNotNull(writers[selector]) { "Unknown enclosed zone selector $selector" }
        buffer.p1(selector)
        writer(buffer, packet)
    }
}
