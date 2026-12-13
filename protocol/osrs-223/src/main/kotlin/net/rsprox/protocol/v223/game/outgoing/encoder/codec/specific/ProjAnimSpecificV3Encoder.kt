package net.rsprox.protocol.v223.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV3
import net.rsprox.protocol.v223.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificV3Encoder : MessageEncoder<GameServerProt, ProjAnimSpecificV3> {
    override val prot: GameServerProt = GameServerProt.PROJANIM_SPECIFIC_V3

    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecificV3,
    ) {
        buffer.p1(message.angle)
        buffer.p3Alt2(message.targetIndex)
        buffer.p1Alt1(message.deltaZ)
        buffer.p2Alt1(message.endTime)
        buffer.p1Alt2(message.endHeight)
        buffer.p1Alt3(message.deltaX)
        buffer.p1Alt3(message.startHeight)
        buffer.p2Alt1(message.id)
        buffer.p2Alt3(message.progress)
        buffer.p2Alt2(message.startTime)
        buffer.p3(message.coordInBuildArea.packedMedium)
    }
}
