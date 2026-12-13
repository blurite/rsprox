package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.ProjAnimSpecific
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, ProjAnimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecific,
    ) {
        buffer.p1Alt1(message.endHeight)
        buffer.p1Alt2(message.flags)
        buffer.p2Alt1(message.progress)
        buffer.p1Alt3(message.deltaX)
        buffer.p2Alt3(message.endTime)
        buffer.p3(message.source)
        buffer.p2Alt1(message.startZ)
        buffer.p2Alt2(message.id)
        buffer.p1Alt1(message.angle)
        buffer.p2Alt3(message.startX)
        buffer.p1Alt2(message.deltaZ)
        buffer.p1Alt3(message.startHeight)
        buffer.p1Alt3(message.level)
        buffer.p2Alt2(message.startTime)
        buffer.p3(message.target)
    }
}
