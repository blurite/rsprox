package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.UpdateUid192

@Consistent
public class UpdateUid192Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateUid192> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateUid192,
    ) {
        require(message.uid.size == 24) { "UID must have 24 bytes" }
        for (value in message.uid) {
            buffer.p1(value)
        }
        buffer.p4(message.crc)
    }
}
