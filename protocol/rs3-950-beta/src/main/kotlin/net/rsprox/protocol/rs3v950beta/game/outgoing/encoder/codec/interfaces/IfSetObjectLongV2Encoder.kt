package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetObjectLongV2
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetObjectLongV2Encoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetObjectLongV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetObjectLongV2,
    ) {
        buffer.p3Alt1(message.objId)
        buffer.p8Alt2(message.quantity)
        buffer.p4Alt1(message.combinedId.combinedId)
    }
}
