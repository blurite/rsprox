package net.rsprox.protocol.v225.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV4
import net.rsprox.protocol.v225.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificV4Encoder : MessageEncoder<GameServerProt, ProjAnimSpecificV4> {
    override val prot: GameServerProt = GameServerProt.PROJANIM_SPECIFIC_V4

    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecificV4,
    ) {
        buffer.p1Alt1(message.angle)
        buffer.p1Alt1(message.deltaZ)
        buffer.p1(message.deltaX)
        buffer.p3Alt2(message.sourceIndex)
        buffer.p2(message.progress)
        buffer.p2Alt1(message.endTime)
        buffer.p1Alt1(message.endHeight)
        buffer.p3Alt1(message.targetIndex)
        buffer.p2Alt1(message.id)
        buffer.p1(message.startHeight)
        buffer.p3(message.coordInBuildArea.packedMedium)
        buffer.p2Alt3(message.startTime)
    }
}
