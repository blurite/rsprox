package net.rsprox.protocol.v234.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetAngle
import net.rsprox.protocol.v234.game.outgoing.decoder.prot.GameServerProt

internal class IfSetAngleEncoder : MessageEncoder<GameServerProt, IfSetAngle> {
    override val prot: GameServerProt = GameServerProt.IF_SETANGLE

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetAngle,
    ) {
        buffer.p2Alt1(message.angleY)
        buffer.p4(message.combinedId.combinedId)
        buffer.p2Alt1(message.angleX)
        buffer.p2Alt3(message.zoom)
    }
}
