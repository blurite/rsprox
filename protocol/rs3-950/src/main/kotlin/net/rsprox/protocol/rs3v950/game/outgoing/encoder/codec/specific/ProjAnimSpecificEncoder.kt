package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.ProjAnimSpecific
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, ProjAnimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: ProjAnimSpecific,
    ) {
        buffer.p3Alt2(message.target)
        buffer.p1Alt2(message.endHeight)
        buffer.p2Alt1(message.startZ)
        buffer.p1Alt2(message.deltaZ)
        buffer.p2(message.startTime)
        buffer.p1Alt2(message.startHeight)
        buffer.p1(message.flags)
        buffer.p2Alt1(message.progress)
        buffer.p2Alt1(message.startX)
        buffer.p2Alt3(message.endTime)
        buffer.p1(message.angle)
        buffer.p3(message.source)
        buffer.p1Alt1(message.deltaX)
        buffer.p2(message.id)
        buffer.p1(message.level)
    }
}
