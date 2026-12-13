package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSub
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSub> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSub,
    ) {
        require(message.reserved.size == 16) { "Incorrect reserved interface payload size" }
        buffer.p4Alt2(message.destinationCombinedId.combinedId)
        buffer.writeReservedBytes(message.reserved, offset = 0, length = 16)
        buffer.p2(message.childId)
        buffer.p1Alt1(message.layer)
    }
}
