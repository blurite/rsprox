package net.rsprox.protocol.v236.game.incoming.encoder.codec.worldentities

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntity
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v236.game.incoming.decoder.prot.GameClientProt

internal class OpWorldEntity3Encoder : MessageEncoder<GameClientProt, OpWorldEntity> {
    override val prot: GameClientProt = GameClientProt.OPWORLDENTITY3

    override fun encode(
        buffer: JagByteBuf,
        message: OpWorldEntity,
    ) {
        require(message.op == 3) { "OPWORLDENTITY3 requires op 3" }
        buffer.p1Alt1(message.controlKey.toInt())
        buffer.p2Alt1(message.index)
    }
}
