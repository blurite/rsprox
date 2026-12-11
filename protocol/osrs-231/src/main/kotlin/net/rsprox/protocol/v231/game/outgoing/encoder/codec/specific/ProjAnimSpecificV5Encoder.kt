package net.rsprox.protocol.v231.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV5
import net.rsprox.protocol.v231.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificV5Encoder : MessageEncoder<GameServerProt, ProjAnimSpecificV5> {
    override val prot: GameServerProt = GameServerProt.PROJANIM_SPECIFIC_V5

    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecificV5,
    ) {
        buffer.p4Alt1(message.start.packed)
        buffer.p3Alt1(message.targetIndex)
        buffer.p2Alt1(message.startHeight)
        buffer.p4Alt3(message.end.packed)
        buffer.p1Alt3(message.angle)
        buffer.p3Alt1(message.sourceIndex)
        buffer.p2Alt1(message.startTime)
        buffer.p2Alt1(message.id)
        buffer.p2(message.endHeight)
        buffer.p2Alt1(message.endTime)
        buffer.p2Alt1(message.progress)
    }
}
