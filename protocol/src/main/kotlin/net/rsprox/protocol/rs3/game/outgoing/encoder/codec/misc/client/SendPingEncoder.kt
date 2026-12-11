package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.SendPing

@Consistent
public class SendPingEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SendPing> {
    override fun encode(
        buffer: JagByteBuf,
        message: SendPing,
    ) {
        buffer.p4(message.echo0)
        buffer.p4(message.echo1)
    }
}
