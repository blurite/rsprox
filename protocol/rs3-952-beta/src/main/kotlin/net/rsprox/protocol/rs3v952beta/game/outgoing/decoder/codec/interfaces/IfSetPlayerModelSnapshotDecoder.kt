package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedId
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerModelSnapshot
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetPlayerModelSnapshotDecoder : ProxyMessageDecoder<IfSetPlayerModelSnapshot> {
    override val prot: ClientProt = GameServerProt.IF_SETPLAYERMODEL_SNAPSHOT

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetPlayerModelSnapshot {
        val combinedId = buffer.gCombinedId()
        val snapshotSlot = buffer.g1Alt1()
        return IfSetPlayerModelSnapshot(
            combinedId,
            snapshotSlot,
        )
    }
}
