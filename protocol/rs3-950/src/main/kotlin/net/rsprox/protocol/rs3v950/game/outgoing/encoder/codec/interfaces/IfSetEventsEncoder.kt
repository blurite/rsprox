package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetEvents
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class IfSetEventsEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetEvents> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetEvents,
    ) {
        buffer.p4Alt2(message.settings)
        buffer.p2(message.toSlot)
        buffer.p2Alt2(message.fromSlot)
        buffer.p4Alt1(message.combinedId.combinedId)
    }
}
