package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetScrollPos
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class IfSetScrollPosEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetScrollPos> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetScrollPos,
    ) {
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p2Alt1(message.scrollPos)
    }
}
