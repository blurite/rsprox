package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerHeadSnapshot
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerHeadSnapshotEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetPlayerHeadSnapshot> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerHeadSnapshot,
    ) {
        buffer.p1Alt3(message.slot)
        buffer.p4Alt3(message.combinedId.combinedId)
    }
}
