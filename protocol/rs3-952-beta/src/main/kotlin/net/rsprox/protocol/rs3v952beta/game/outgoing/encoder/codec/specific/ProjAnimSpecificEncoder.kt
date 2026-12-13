package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.ProjAnimSpecific
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, ProjAnimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecific,
    ) {
        buffer.p3Alt3(message.source)
        buffer.p1Alt3(message.deltaX)
        buffer.p2Alt1(message.progress)
        buffer.p2Alt1(message.startZ)
        buffer.p2Alt1(message.endTime)
        buffer.p2(message.id)
        buffer.p1Alt3(message.endHeight)
        buffer.p1(message.angle)
        buffer.p2Alt3(message.startTime)
        buffer.p1(message.flags)
        buffer.p2Alt3(message.startX)
        buffer.p1Alt2(message.deltaZ)
        buffer.p1Alt1(message.level)
        buffer.p3Alt3(message.target)
        buffer.p1Alt1(message.startHeight)
    }
}
