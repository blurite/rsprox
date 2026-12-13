package net.rsprox.protocol.v231.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelBodyType
import net.rsprox.protocol.v231.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerModelBodyTypeEncoder : MessageEncoder<GameServerProt, IfSetPlayerModelBodyType> {
    override val prot: GameServerProt = GameServerProt.IF_SETPLAYERMODEL_BODYTYPE

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerModelBodyType,
    ) {
        buffer.p4Alt1(message.combinedId.combinedId)
        buffer.p1Alt1(message.bodyType)
    }
}
