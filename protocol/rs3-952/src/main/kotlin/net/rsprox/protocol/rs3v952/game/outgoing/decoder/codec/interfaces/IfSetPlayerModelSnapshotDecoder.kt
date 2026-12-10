package net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt3
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerModelSnapshot
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetPlayerModelSnapshotDecoder : ProxyMessageDecoder<IfSetPlayerModelSnapshot> {
    override val prot: ClientProt = GameServerProt.IF_SETPLAYERMODEL_SNAPSHOT

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetPlayerModelSnapshot {
        val snapshotSlot = buffer.g1Alt1()
        val combinedId = buffer.gCombinedIdAlt3()
        return IfSetPlayerModelSnapshot(
            combinedId,
            snapshotSlot,
        )
    }
}
