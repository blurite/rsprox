package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveNpc
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubActiveNpcEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSubActiveNpc> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSubActiveNpc,
    ) {
        require(message.reserved.size == 16) { "Incorrect reserved interface payload size" }
        buffer.p1Alt3(message.layer)
        buffer.writeReservedBytes(message.reserved, offset = 0, length = 12)
        buffer.p2Alt1(message.npcIndex)
        buffer.p4Alt2(message.destinationCombinedId.combinedId)
        buffer.writeReservedBytes(message.reserved, offset = 12, length = 4)
        buffer.p2Alt3(message.interfaceId)
    }
}
