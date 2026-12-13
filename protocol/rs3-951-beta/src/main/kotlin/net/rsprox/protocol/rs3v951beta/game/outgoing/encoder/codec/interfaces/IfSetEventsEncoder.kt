package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetEvents
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetEventsEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetEvents> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetEvents,
    ) {
        buffer.p2Alt1(message.fromSlot)
        buffer.p4Alt3(message.combinedId.combinedId)
        buffer.p4Alt2(message.settings)
        buffer.p2Alt1(message.toSlot)
    }
}
