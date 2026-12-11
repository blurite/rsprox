package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.ProjAnimSpecificV2
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificV2Encoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, ProjAnimSpecificV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecificV2,
    ) {
        buffer.p2(message.startX)
        buffer.p3Alt1(message.source)
        buffer.p2Alt2(message.endHeight)
        buffer.p2Alt2(message.startHeight)
        buffer.p1Alt2(message.deltaZ)
        buffer.p1(message.angle)
        buffer.p1(message.flags)
        buffer.p2Alt3(message.startZ)
        buffer.p2Alt3(message.progress)
        buffer.p3Alt3(message.endOffset.packed)
        buffer.p2Alt2(message.id)
        buffer.p2Alt2(message.startTime)
        buffer.p3Alt2(message.startOffset.packed)
        buffer.p2Alt2(message.endTime)
        buffer.p1Alt2(message.level)
        buffer.p3(message.target)
        buffer.p1Alt2(message.deltaX)
    }
}
