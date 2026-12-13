package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.ProjAnimSpecific
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, ProjAnimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecific,
    ) {
        buffer.p1Alt1(message.level)
        buffer.p2(message.progress)
        buffer.p3Alt1(message.source)
        buffer.p2Alt2(message.startTime)
        buffer.p1Alt3(message.angle)
        buffer.p1Alt1(message.startHeight)
        buffer.p1Alt2(message.deltaX)
        buffer.p2(message.id)
        buffer.p2Alt2(message.startX)
        buffer.p1(message.deltaZ)
        buffer.p2Alt3(message.startZ)
        buffer.p2Alt1(message.endTime)
        buffer.p1Alt2(message.endHeight)
        buffer.p3(message.target)
        buffer.p1(message.flags)
    }
}
