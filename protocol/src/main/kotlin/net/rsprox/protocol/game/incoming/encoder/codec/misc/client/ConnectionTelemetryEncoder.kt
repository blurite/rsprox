package net.rsprox.protocol.game.incoming.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.client.ConnectionTelemetry

@Consistent
public class ConnectionTelemetryEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ConnectionTelemetry> {
    override fun encode(
        buffer: JagByteBuf,
        message: ConnectionTelemetry,
    ) {
        buffer.p2(message.connectionLostDuration)
        buffer.p2(message.loginDuration)
        buffer.p2(0)
        buffer.p2(message.clientState)
        buffer.p2(0)
        buffer.p2(message.loginCount)
        buffer.p2(0)
    }
}
