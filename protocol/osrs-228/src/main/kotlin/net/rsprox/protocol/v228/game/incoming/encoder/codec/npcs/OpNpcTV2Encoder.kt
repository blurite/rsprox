package net.rsprox.protocol.v228.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.npcs.OpNpcTV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v228.game.incoming.decoder.prot.GameClientProt

internal class OpNpcTV2Encoder : MessageEncoder<GameClientProt, OpNpcTV2> {
    override val prot: GameClientProt = GameClientProt.OPNPCT_V2

    override fun encode(
        buffer: JagByteBuf,
        message: OpNpcTV2,
    ) {
        buffer.p1Alt3(message.controlKey.toInt())
        buffer.p2Alt3(message.index)
        buffer.p2Alt1(message.selectedSub)
        buffer.p4Alt2(message.selectedCombinedId)
        buffer.p2Alt3(message.selectedObj)
    }
}
