package net.rsprox.protocol.rs3v952.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.objs.OpObjT
import net.rsprox.protocol.rs3v952.game.incoming.decoder.prot.GameClientProt

internal class OpObjTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpObjT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpObjT,
    ) {
        buffer.p2(message.selectedSub)
        buffer.p3Alt3(message.id)
        buffer.p2Alt1(message.z)
        buffer.p2Alt3(message.x)
        buffer.p4(message.selectedCombinedId)
        buffer.p1Alt3(message.flags)
        buffer.p3(message.selectedObj)
    }
}
