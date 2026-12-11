package net.rsprox.protocol.v228.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetEvents
import net.rsprox.protocol.v228.game.outgoing.decoder.prot.GameServerProt

internal class IfSetEventsEncoder : MessageEncoder<GameServerProt, IfSetEvents> {
    override val prot: GameServerProt = GameServerProt.IF_SETEVENTS

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetEvents,
    ) {
        buffer.p4Alt3(message.events)
        buffer.p4Alt3(message.combinedId.combinedId)
        buffer.p2Alt3(message.end)
        buffer.p2(message.start)
    }
}
