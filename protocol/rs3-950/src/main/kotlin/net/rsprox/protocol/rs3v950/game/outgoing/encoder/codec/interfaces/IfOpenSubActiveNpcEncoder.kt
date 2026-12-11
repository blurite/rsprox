package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveNpc
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubActiveNpcEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSubActiveNpc> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSubActiveNpc,
    ) {
        buffer.p4Alt2(requireNotNull(message.xtea0))
        buffer.p2Alt2(message.npcIndex)
        buffer.p2Alt1(message.interfaceId)
        buffer.p4(requireNotNull(message.xtea1))
        buffer.p4Alt3(message.destinationCombinedId.combinedId)
        buffer.p4Alt2(requireNotNull(message.xtea2))
        buffer.p4(requireNotNull(message.xtea3))
        buffer.p1Alt2(message.layer)
    }
}
