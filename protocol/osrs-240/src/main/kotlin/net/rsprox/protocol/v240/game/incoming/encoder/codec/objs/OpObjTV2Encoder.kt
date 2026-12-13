package net.rsprox.protocol.v240.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.objs.OpObjTV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v240.game.incoming.decoder.prot.GameClientProt

internal class OpObjTV2Encoder : MessageEncoder<GameClientProt, OpObjTV2> {
    override val prot: GameClientProt = GameClientProt.OPOBJT_V2

    override fun encode(
        buffer: JagByteBuf,
        message: OpObjTV2,
    ) {
        buffer.p2(message.x)
        buffer.p4(message.selectedCombinedId)
        buffer.p1Alt3(message.controlKey.toInt())
        buffer.p2Alt1(message.selectedSub)
        buffer.p2Alt3(message.z)
        buffer.p2Alt3(message.id)
        buffer.p2(message.selectedObj)
    }
}
