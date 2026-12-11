package net.rsprox.protocol.v239.game.incoming.encoder.codec.worldentities

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntityT
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v239.game.incoming.decoder.prot.GameClientProt

internal class OpWorldEntityTEncoder : MessageEncoder<GameClientProt, OpWorldEntityT> {
    override val prot: GameClientProt = GameClientProt.OPWORLDENTITYT

    override fun encode(
        buffer: JagByteBuf,
        message: OpWorldEntityT,
    ) {
        buffer.p2Alt2(message.index)
        buffer.p4Alt2(message.selectedCombinedId)
        buffer.p2Alt3(message.selectedObj)
        buffer.p2Alt3(message.selectedSub)
        buffer.p1Alt2(message.controlKey.toInt())
    }
}
