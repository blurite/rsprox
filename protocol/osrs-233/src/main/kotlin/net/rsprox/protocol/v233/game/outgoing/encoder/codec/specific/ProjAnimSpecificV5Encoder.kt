package net.rsprox.protocol.v233.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV5
import net.rsprox.protocol.v233.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificV5Encoder : MessageEncoder<GameServerProt, ProjAnimSpecificV5> {
    override val prot: GameServerProt = GameServerProt.PROJANIM_SPECIFIC_V5

    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecificV5,
    ) {
        buffer.p4Alt1(message.start.packed)
        buffer.p2Alt2(message.startHeight)
        buffer.p2(message.endHeight)
        buffer.p2Alt3(message.id)
        buffer.p4Alt2(message.end.packed)
        buffer.p1Alt2(message.angle)
        buffer.p2Alt2(message.startTime)
        buffer.p3Alt2(message.sourceIndex)
        buffer.p3Alt3(message.targetIndex)
        buffer.p2(message.progress)
        buffer.p2Alt3(message.endTime)
    }
}
