package net.rsprox.protocol.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.crypto.crc.CyclicRedundancyCheck
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.UpdateUid192

@Consistent
public class UpdateUid192Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateUid192> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateUid192,
    ) {
        buffer.pdata(message.uid)
        buffer.p4(CyclicRedundancyCheck.computeCrc32(message.uid))
    }
}
