package net.rsprox.protocol.v231.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelBaseColour
import net.rsprox.protocol.v231.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerModelBaseColourEncoder : MessageEncoder<GameServerProt, IfSetPlayerModelBaseColour> {
    override val prot: GameServerProt = GameServerProt.IF_SETPLAYERMODEL_BASECOLOUR

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerModelBaseColour,
    ) {
        buffer.p1Alt1(message.colour)
        buffer.p1Alt2(message.index)
        buffer.p4Alt2(message.combinedId.combinedId)
    }
}
