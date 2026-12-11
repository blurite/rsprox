package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetAngle
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class IfSetAngleEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetAngle> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetAngle,
    ) {
        buffer.p2Alt1(message.angleY)
        buffer.p4Alt1(message.combinedId.combinedId)
        buffer.p2(message.zoom)
        buffer.p2Alt1(message.angleX)
    }
}
