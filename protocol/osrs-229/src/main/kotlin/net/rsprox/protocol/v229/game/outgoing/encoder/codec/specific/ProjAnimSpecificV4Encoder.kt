package net.rsprox.protocol.v229.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV4
import net.rsprox.protocol.v229.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificV4Encoder : MessageEncoder<GameServerProt, ProjAnimSpecificV4> {
    override val prot: GameServerProt = GameServerProt.PROJANIM_SPECIFIC_V4

    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecificV4,
    ) {
        buffer.p1Alt2(message.startHeight)
        buffer.p3Alt2(message.coordInBuildArea.packedMedium)
        buffer.p3Alt3(message.targetIndex)
        buffer.p2Alt3(message.endTime)
        buffer.p1(message.deltaZ)
        buffer.p1Alt2(message.endHeight)
        buffer.p2Alt2(message.id)
        buffer.p3Alt3(message.sourceIndex)
        buffer.p2Alt1(message.progress)
        buffer.p2Alt2(message.startTime)
        buffer.p1Alt2(message.deltaX)
        buffer.p1(message.angle)
    }
}
