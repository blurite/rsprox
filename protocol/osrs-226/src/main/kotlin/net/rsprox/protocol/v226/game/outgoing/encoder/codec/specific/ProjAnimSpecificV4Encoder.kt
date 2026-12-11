package net.rsprox.protocol.v226.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV4
import net.rsprox.protocol.v226.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificV4Encoder : MessageEncoder<GameServerProt, ProjAnimSpecificV4> {
    override val prot: GameServerProt = GameServerProt.PROJANIM_SPECIFIC_V4

    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecificV4,
    ) {
        buffer.p2(message.id)
        buffer.p1Alt1(message.endHeight)
        buffer.p1(message.startHeight)
        buffer.p3(message.sourceIndex)
        buffer.p1Alt2(message.angle)
        buffer.p3Alt3(message.coordInBuildArea.packedMedium)
        buffer.p2(message.startTime)
        buffer.p2Alt3(message.endTime)
        buffer.p2Alt3(message.progress)
        buffer.p1Alt2(message.deltaX)
        buffer.p3Alt3(message.targetIndex)
        buffer.p1Alt1(message.deltaZ)
    }
}
