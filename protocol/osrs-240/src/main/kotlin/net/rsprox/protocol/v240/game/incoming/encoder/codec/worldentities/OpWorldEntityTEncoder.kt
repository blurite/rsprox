package net.rsprox.protocol.v240.game.incoming.encoder.codec.worldentities

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntityT
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v240.game.incoming.decoder.prot.GameClientProt

internal class OpWorldEntityTEncoder : MessageEncoder<GameClientProt, OpWorldEntityT> {
    override val prot: GameClientProt = GameClientProt.OPWORLDENTITYT

    override fun encode(
        buffer: JagByteBuf,
        message: OpWorldEntityT,
    ) {
        buffer.p2Alt3(message.index)
        buffer.p2Alt2(message.selectedSub)
        buffer.p2(message.selectedObj)
        buffer.p4(message.selectedCombinedId)
        buffer.p1Alt3(message.controlKey.toInt())
    }
}
