package net.rsprox.protocol.v239.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLocV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v239.game.incoming.decoder.prot.GameClientProt

internal class OpLoc2V2Encoder : MessageEncoder<GameClientProt, OpLocV2> {
    override val prot: GameClientProt = GameClientProt.OPLOC2_V2

    override fun encode(
        buffer: JagByteBuf,
        message: OpLocV2,
    ) {
        require(message.op == 2) { "OPLOC2_V2 requires op 2" }
        buffer.p2Alt3(message.z)
        buffer.p2Alt3(message.id)
        buffer.p2(message.x)
        buffer.p1Alt2(message.subop)
        buffer.p1(message.controlKey.toInt())
    }
}
