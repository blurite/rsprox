package net.rsprox.protocol.v236.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.npcs.OpNpcTV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v236.game.incoming.decoder.prot.GameClientProt

internal class OpNpcTV2Encoder : MessageEncoder<GameClientProt, OpNpcTV2> {
    override val prot: GameClientProt = GameClientProt.OPNPCT_V2

    override fun encode(
        buffer: JagByteBuf,
        message: OpNpcTV2,
    ) {
        buffer.p2Alt2(message.index)
        buffer.p2Alt3(message.selectedSub)
        buffer.p4Alt3(message.selectedCombinedId)
        buffer.p1Alt1(message.controlKey.toInt())
        buffer.p2Alt2(message.selectedObj)
    }
}
