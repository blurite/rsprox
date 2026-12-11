package net.rsprox.protocol.v231.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetAngle
import net.rsprox.protocol.v231.game.outgoing.decoder.prot.GameServerProt

internal class IfSetAngleEncoder : MessageEncoder<GameServerProt, IfSetAngle> {
    override val prot: GameServerProt = GameServerProt.IF_SETANGLE

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetAngle,
    ) {
        buffer.p2Alt3(message.zoom)
        buffer.p2Alt3(message.angleY)
        buffer.p2Alt2(message.angleX)
        buffer.p4Alt2(message.combinedId.combinedId)
    }
}
