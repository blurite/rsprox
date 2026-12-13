package net.rsprox.protocol.v223.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetEvents
import net.rsprox.protocol.v223.game.outgoing.decoder.prot.GameServerProt

internal class IfSetEventsEncoder : MessageEncoder<GameServerProt, IfSetEvents> {
    override val prot: GameServerProt = GameServerProt.IF_SETEVENTS

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetEvents,
    ) {
        buffer.p2Alt2(message.end)
        buffer.p2Alt3(message.start)
        buffer.p4Alt1(message.events)
        buffer.p4Alt1(message.combinedId.combinedId)
    }
}
