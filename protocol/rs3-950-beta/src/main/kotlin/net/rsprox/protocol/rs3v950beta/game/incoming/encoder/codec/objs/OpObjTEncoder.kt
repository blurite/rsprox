package net.rsprox.protocol.rs3v950beta.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.objs.OpObjT
import net.rsprox.protocol.rs3v950beta.game.incoming.decoder.prot.GameClientProt

internal class OpObjTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpObjT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpObjT,
    ) {
        buffer.p1(message.flags)
        buffer.p2(message.selectedSub)
        buffer.p3Alt2(message.id)
        buffer.p2Alt2(message.x)
        buffer.p3(message.selectedObj)
        buffer.p4Alt3(message.selectedCombinedId)
        buffer.p2Alt1(message.z)
    }
}
