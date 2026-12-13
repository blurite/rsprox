package net.rsprox.protocol.v236.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.objs.OpObjTV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v236.game.incoming.decoder.prot.GameClientProt

internal class OpObjTV2Encoder : MessageEncoder<GameClientProt, OpObjTV2> {
    override val prot: GameClientProt = GameClientProt.OPOBJT_V2

    override fun encode(
        buffer: JagByteBuf,
        message: OpObjTV2,
    ) {
        buffer.p4Alt2(message.selectedCombinedId)
        buffer.p2Alt2(message.z)
        buffer.p2Alt3(message.id)
        buffer.p1Alt2(message.controlKey.toInt())
        buffer.p2(message.selectedObj)
        buffer.p2Alt1(message.x)
        buffer.p2(message.selectedSub)
    }
}
