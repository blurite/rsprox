package net.rsprox.protocol.v225.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetObject
import net.rsprox.protocol.v225.game.outgoing.decoder.prot.GameServerProt

internal class IfSetObjectEncoder : MessageEncoder<GameServerProt, IfSetObject> {
    override val prot: GameServerProt = GameServerProt.IF_SETOBJECT

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetObject,
    ) {
        buffer.p2Alt1(message.obj)
        buffer.p4Alt2(message.count)
        buffer.p4Alt1(message.combinedId.combinedId)
    }
}
