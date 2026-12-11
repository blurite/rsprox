package net.rsprox.protocol.v237.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetModelV2
import net.rsprox.protocol.v237.game.outgoing.decoder.prot.GameServerProt

internal class IfSetModelV2Encoder : MessageEncoder<GameServerProt, IfSetModelV2> {
    override val prot: GameServerProt = GameServerProt.IF_SETMODEL_V2

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetModelV2,
    ) {
        buffer.p4Alt1(message.model)
        buffer.p4Alt3(message.combinedId.combinedId)
    }
}
