package net.rsprox.protocol.rs3v950beta.game.incoming.decoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.SendSnapshot
import net.rsprox.protocol.session.Session

@Consistent
internal class SendSnapshotDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<SendSnapshot> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SendSnapshot {
        val name = buffer.gStringCp1252()
        val categoryIndex = buffer.g1()
        val includeImage = buffer.g1()
        val description = buffer.gStringCp1252()
        return SendSnapshot(
            name,
            categoryIndex,
            includeImage,
            description,
        )
    }
}
