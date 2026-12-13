package net.rsprox.protocol.rs3v950.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.objs.OpObjT
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt

internal class OpObjTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpObjT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpObjT,
    ) {
        buffer.p2Alt1(message.x)
        buffer.p1Alt2(message.flags)
        buffer.p2Alt2(message.selectedSub)
        buffer.p3Alt1(message.selectedObj)
        buffer.p2(message.z)
        buffer.p4(message.selectedCombinedId)
        buffer.p3Alt3(message.id)
    }
}
