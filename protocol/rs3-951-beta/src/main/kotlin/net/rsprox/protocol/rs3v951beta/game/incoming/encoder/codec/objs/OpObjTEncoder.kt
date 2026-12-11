package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.objs.OpObjT
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

internal class OpObjTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpObjT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpObjT,
    ) {
        buffer.p3Alt3(message.id)
        buffer.p2Alt3(message.x)
        buffer.p3Alt3(message.selectedObj)
        buffer.p1Alt1(message.flags)
        buffer.p4Alt3(message.selectedCombinedId)
        buffer.p2Alt2(message.selectedSub)
        buffer.p2Alt3(message.z)
    }
}
