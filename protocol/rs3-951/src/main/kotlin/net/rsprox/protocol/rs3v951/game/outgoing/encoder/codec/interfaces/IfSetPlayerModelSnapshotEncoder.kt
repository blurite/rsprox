package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerModelSnapshot
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerModelSnapshotEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetPlayerModelSnapshot> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerModelSnapshot,
    ) {
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p1Alt2(message.slot)
    }
}
