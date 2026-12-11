package net.rsprox.protocol.v233.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfOpenTop
import net.rsprox.protocol.v233.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenTopEncoder : MessageEncoder<GameServerProt, IfOpenTop> {
    override val prot: GameServerProt = GameServerProt.IF_OPENTOP

    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenTop,
    ) {
        buffer.p2Alt1(message.interfaceId)
    }
}
