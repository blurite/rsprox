package net.rsprox.protocol.v243.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLocV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v243.game.incoming.decoder.prot.GameClientProt

internal class OpLoc3V2Encoder : MessageEncoder<GameClientProt, OpLocV2> {
    override val prot: GameClientProt = GameClientProt.OPLOC3_V2

    override fun encode(
        buffer: JagByteBuf,
        message: OpLocV2,
    ) {
        require(message.op == 3) { "OPLOC3_V2 requires op 3" }
        buffer.p1(message.subop)
        buffer.p1Alt3(message.controlKey.toInt())
        buffer.p2Alt1(message.id)
        buffer.p2Alt2(message.z)
        buffer.p2Alt3(message.x)
    }
}
