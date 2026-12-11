package net.rsprox.protocol.v227.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetObject
import net.rsprox.protocol.v227.game.outgoing.decoder.prot.GameServerProt

internal class IfSetObjectEncoder : MessageEncoder<GameServerProt, IfSetObject> {
    override val prot: GameServerProt = GameServerProt.IF_SETOBJECT

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetObject,
    ) {
        buffer.p4Alt3(message.combinedId.combinedId)
        buffer.p4Alt3(message.count)
        buffer.p2Alt2(message.obj)
    }
}
