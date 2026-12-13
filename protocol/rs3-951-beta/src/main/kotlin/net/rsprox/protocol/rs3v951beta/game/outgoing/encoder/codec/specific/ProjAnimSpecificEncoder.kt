package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.ProjAnimSpecific
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, ProjAnimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecific,
    ) {
        buffer.p2Alt3(message.endTime)
        buffer.p3(message.target)
        buffer.p2Alt3(message.startTime)
        buffer.p2Alt3(message.startZ)
        buffer.p3Alt1(message.source)
        buffer.p1(message.startHeight)
        buffer.p2Alt2(message.id)
        buffer.p1Alt2(message.angle)
        buffer.p2Alt3(message.startX)
        buffer.p1(message.flags)
        buffer.p1(message.deltaX)
        buffer.p1Alt1(message.deltaZ)
        buffer.p1(message.level)
        buffer.p2(message.progress)
        buffer.p1Alt3(message.endHeight)
    }
}
