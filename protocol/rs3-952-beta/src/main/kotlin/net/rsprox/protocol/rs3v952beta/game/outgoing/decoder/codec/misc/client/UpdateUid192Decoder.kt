package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.crypto.crc.CyclicRedundancyCheck
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.UpdateUid192
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class UpdateUid192Decoder : ProxyMessageDecoder<UpdateUid192> {
    override val prot: ClientProt = GameServerProt.UPDATE_UID192

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateUid192 {
        val uid = ByteArray(UID_LENGTH)
        buffer.gdata(uid)
        val crc = buffer.g4()
        val valid = CyclicRedundancyCheck.computeCrc32(uid) == crc
        return UpdateUid192(
            uid.map { it.toInt() and 0xFF },
            crc,
            valid,
        )
    }

    private companion object {
        const val UID_LENGTH = 24
    }
}
