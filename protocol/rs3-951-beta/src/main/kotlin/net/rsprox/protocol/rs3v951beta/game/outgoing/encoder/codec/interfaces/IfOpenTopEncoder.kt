package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenTop
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenTopEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenTop> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenTop,
    ) {
        require(message.reserved.size == 17) { "Incorrect reserved interface payload size" }
        buffer.writeReservedBytes(message.reserved, offset = 0, length = 5)
        buffer.p2Alt1(message.interfaceId)
        buffer.writeReservedBytes(message.reserved, offset = 5, length = 12)
    }
}
