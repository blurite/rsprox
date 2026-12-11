package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActivePlayer
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubActivePlayerEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSubActivePlayer> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSubActivePlayer,
    ) {
        buffer.p4Alt2(requireNotNull(message.xtea0))
        buffer.p4Alt1(requireNotNull(message.xtea1))
        buffer.p2(message.playerIndex)
        buffer.p4Alt3(message.destinationCombinedId.combinedId)
        buffer.p4Alt3(requireNotNull(message.xtea2))
        buffer.p4Alt2(requireNotNull(message.xtea3))
        buffer.p2Alt1(message.interfaceId)
        buffer.p1Alt3(message.layer)
    }
}
