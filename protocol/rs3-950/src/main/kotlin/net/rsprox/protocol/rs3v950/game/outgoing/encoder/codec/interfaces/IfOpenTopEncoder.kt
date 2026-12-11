package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenTop
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenTopEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenTop> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenTop,
    ) {
        buffer.p2Alt1(message.interfaceId)
        buffer.p4(requireNotNull(message.xtea0))
        buffer.p4Alt3(requireNotNull(message.xtea1))
        buffer.p4(requireNotNull(message.xtea2))
        buffer.p1(requireNotNull(message.unused))
        buffer.p4Alt3(requireNotNull(message.xtea3))
    }
}
