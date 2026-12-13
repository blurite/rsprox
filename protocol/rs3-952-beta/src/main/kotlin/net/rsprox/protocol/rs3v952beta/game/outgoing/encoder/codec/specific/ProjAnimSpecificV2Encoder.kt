package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.ProjAnimSpecificV2
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificV2Encoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, ProjAnimSpecificV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecificV2,
    ) {
        buffer.p3Alt1(message.source)
        buffer.p1Alt3(message.deltaX)
        buffer.p3Alt1(message.target)
        buffer.p2Alt1(message.startTime)
        buffer.p2Alt1(message.startHeight)
        buffer.p1Alt2(message.level)
        buffer.p2Alt1(message.endHeight)
        buffer.p2Alt3(message.progress)
        buffer.p3Alt2(message.startOffset.packed)
        buffer.p3Alt1(message.endOffset.packed)
        buffer.p2Alt3(message.startX)
        buffer.p2(message.endTime)
        buffer.p1(message.deltaZ)
        buffer.p2(message.startZ)
        buffer.p2Alt2(message.id)
        buffer.p1Alt2(message.flags)
        buffer.p1Alt3(message.angle)
    }
}
