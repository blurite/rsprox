package net.rsprox.protocol.v239.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.objs.ExamineObjV2
import net.rsprox.protocol.v239.game.incoming.decoder.prot.GameClientProt

internal class ExamineObjV2Encoder : MessageEncoder<GameClientProt, ExamineObjV2> {
    override val prot: GameClientProt = GameClientProt.EXAMINE_OBJ_V2

    override fun encode(
        buffer: JagByteBuf,
        message: ExamineObjV2,
    ) {
        buffer.p2Alt2(message.z)
        buffer.p2Alt1(message.id)
        buffer.p2Alt1(message.x)
    }
}
