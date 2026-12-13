package net.rsprox.protocol.v224.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV3
import net.rsprox.protocol.v224.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificV3Encoder : MessageEncoder<GameServerProt, ProjAnimSpecificV3> {
    override val prot: GameServerProt = GameServerProt.PROJANIM_SPECIFIC_V3

    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecificV3,
    ) {
        buffer.p1Alt2(message.startHeight)
        buffer.p1(message.deltaX)
        buffer.p2Alt1(message.progress)
        buffer.p1Alt1(message.angle)
        buffer.p1Alt3(message.endHeight)
        buffer.p2Alt2(message.endTime)
        buffer.p2(message.id)
        buffer.p3(message.targetIndex)
        buffer.p3Alt1(message.coordInBuildArea.packedMedium)
        buffer.p1Alt3(message.deltaZ)
        buffer.p2Alt2(message.startTime)
    }
}
