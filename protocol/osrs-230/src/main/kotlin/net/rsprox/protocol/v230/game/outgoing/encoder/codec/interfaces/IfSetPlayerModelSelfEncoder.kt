package net.rsprox.protocol.v230.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelSelf
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v230.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerModelSelfEncoder : MessageEncoder<GameServerProt, IfSetPlayerModelSelf> {
    override val prot: GameServerProt = GameServerProt.IF_SETPLAYERMODEL_SELF

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerModelSelf,
    ) {
        buffer.p1Alt3(message.copyObjs.toInt())
        buffer.p4Alt2(message.combinedId.combinedId)
    }
}
