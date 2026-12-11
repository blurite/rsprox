package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetEvents
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class IfSetEventsEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetEvents> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetEvents,
    ) {
        buffer.p4(message.settings)
        buffer.p4(message.combinedId.combinedId)
        buffer.p2(message.toSlot)
        buffer.p2Alt3(message.fromSlot)
    }
}
