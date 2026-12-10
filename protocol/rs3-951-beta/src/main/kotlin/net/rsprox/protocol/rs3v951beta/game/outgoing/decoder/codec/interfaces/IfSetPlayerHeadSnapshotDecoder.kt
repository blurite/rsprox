package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt3
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerHeadSnapshot
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetPlayerHeadSnapshotDecoder : ProxyMessageDecoder<IfSetPlayerHeadSnapshot> {
    override val prot: ClientProt = GameServerProt.IF_SETPLAYERHEAD_SNAPSHOT

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetPlayerHeadSnapshot {
        val snapshotSlot = buffer.g1Alt3()
        val combinedId = buffer.gCombinedIdAlt3()
        return IfSetPlayerHeadSnapshot(
            combinedId,
            snapshotSlot,
        )
    }
}
