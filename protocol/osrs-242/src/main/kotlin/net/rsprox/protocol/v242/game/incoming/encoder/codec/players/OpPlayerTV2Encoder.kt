package net.rsprox.protocol.v242.game.incoming.encoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.players.OpPlayerTV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v242.game.incoming.decoder.prot.GameClientProt

internal class OpPlayerTV2Encoder : MessageEncoder<GameClientProt, OpPlayerTV2> {
    override val prot: GameClientProt = GameClientProt.OPPLAYERT_V2

    override fun encode(
        buffer: JagByteBuf,
        message: OpPlayerTV2,
    ) {
        buffer.p1Alt2(message.controlKey.toInt())
        buffer.p4Alt3(message.selectedCombinedId)
        buffer.p2Alt2(message.selectedObj)
        buffer.p2Alt2(message.selectedSub)
        buffer.p2Alt2(message.index)
    }
}
