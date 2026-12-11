package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.ClearPlayerSnapshot
import net.rsprox.protocol.session.Session

@Consistent
public class ClearPlayerSnapshotDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ClearPlayerSnapshot> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ClearPlayerSnapshot {
        val slot = buffer.g1()
        return ClearPlayerSnapshot(slot)
    }
}
