package net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetEventsV2
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt

internal class IfSetEventsV2Encoder : MessageEncoder<GameServerProt, IfSetEventsV2> {
    override val prot: GameServerProt = GameServerProt.IF_SETEVENTS_V2

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetEventsV2,
    ) {
        buffer.p4Alt2(message.events1)
        buffer.p2Alt2(message.start)
        buffer.p4Alt1(message.combinedId.combinedId)
        buffer.p2Alt1(message.end)
        buffer.p4Alt1(message.events2)
    }
}
