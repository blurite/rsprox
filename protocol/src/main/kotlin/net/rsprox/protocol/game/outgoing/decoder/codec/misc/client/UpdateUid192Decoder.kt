package net.rsprox.protocol.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.crypto.crc.CyclicRedundancyCheck
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.misc.client.UpdateUid192
import net.rsprox.protocol.session.Session

@Consistent
public class UpdateUid192Decoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<UpdateUid192> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateUid192 {
        val data = ByteArray(24)
        buffer.gdata(data)
        val expectedCrc = buffer.g4()
        val crc = CyclicRedundancyCheck.computeCrc32(data)
        if (expectedCrc != crc) {
            throw IllegalStateException("CRC Mismatch: $expectedCrc != $crc")
        }
        return UpdateUid192(
            data,
        )
    }
}
