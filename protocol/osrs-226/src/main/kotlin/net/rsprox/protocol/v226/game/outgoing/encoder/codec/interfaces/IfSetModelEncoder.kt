package net.rsprox.protocol.v226.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetModel
import net.rsprox.protocol.v226.game.outgoing.decoder.prot.GameServerProt

internal class IfSetModelEncoder : MessageEncoder<GameServerProt, IfSetModel> {
    override val prot: GameServerProt = GameServerProt.IF_SETMODEL

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetModel,
    ) {
        buffer.p2Alt3(message.model)
        buffer.p4Alt1(message.combinedId.combinedId)
    }
}
