package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetObject
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetObjectEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetObject> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetObject,
    ) {
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p4Alt3(message.count)
        buffer.p3Alt2(message.objId)
    }
}
