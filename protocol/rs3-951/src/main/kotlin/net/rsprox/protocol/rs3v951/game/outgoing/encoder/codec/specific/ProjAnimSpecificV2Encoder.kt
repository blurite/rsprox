package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.ProjAnimSpecificV2
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificV2Encoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, ProjAnimSpecificV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecificV2,
    ) {
        buffer.p2(message.startHeight)
        buffer.p1Alt3(message.deltaX)
        buffer.p1Alt3(message.deltaZ)
        buffer.p1Alt1(message.level)
        buffer.p2Alt1(message.id)
        buffer.p2Alt1(message.endTime)
        buffer.p3Alt3(message.endOffset.packed)
        buffer.p3(message.source)
        buffer.p1(message.flags)
        buffer.p2(message.endHeight)
        buffer.p3Alt3(message.startOffset.packed)
        buffer.p2Alt2(message.progress)
        buffer.p1(message.angle)
        buffer.p3Alt2(message.target)
        buffer.p2Alt3(message.startTime)
        buffer.p2Alt2(message.startX)
        buffer.p2Alt3(message.startZ)
    }
}
