package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveNpc
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubActiveNpcEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSubActiveNpc> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSubActiveNpc,
    ) {
        require(message.reserved.size == 16) { "Incorrect reserved interface payload size" }
        buffer.p2Alt3(message.interfaceId)
        buffer.writeReservedBytes(message.reserved, offset = 0, length = 8)
        buffer.p4(message.destinationCombinedId.combinedId)
        buffer.writeReservedBytes(message.reserved, offset = 8, length = 4)
        buffer.p2Alt3(message.npcIndex)
        buffer.writeReservedBytes(message.reserved, offset = 12, length = 4)
        buffer.p1Alt1(message.layer)
    }
}
