package net.rsprox.protocol.v228.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV4
import net.rsprox.protocol.v228.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificV4Encoder : MessageEncoder<GameServerProt, ProjAnimSpecificV4> {
    override val prot: GameServerProt = GameServerProt.PROJANIM_SPECIFIC_V4

    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecificV4,
    ) {
        buffer.p2Alt1(message.id)
        buffer.p3(message.coordInBuildArea.packedMedium)
        buffer.p2Alt1(message.startTime)
        buffer.p1Alt2(message.deltaX)
        buffer.p2Alt2(message.progress)
        buffer.p1Alt1(message.endHeight)
        buffer.p1Alt2(message.deltaZ)
        buffer.p2(message.endTime)
        buffer.p1Alt1(message.angle)
        buffer.p3Alt2(message.targetIndex)
        buffer.p1Alt2(message.startHeight)
        buffer.p3Alt2(message.sourceIndex)
    }
}
