package net.rsprox.protocol.v238.game.incoming.encoder.codec.worldentities

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntity
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v238.game.incoming.decoder.prot.GameClientProt

internal class OpWorldEntity1Encoder : MessageEncoder<GameClientProt, OpWorldEntity> {
    override val prot: GameClientProt = GameClientProt.OPWORLDENTITY1

    override fun encode(
        buffer: JagByteBuf,
        message: OpWorldEntity,
    ) {
        require(message.op == 1) { "OPWORLDENTITY1 requires op 1" }
        buffer.p2Alt1(message.index)
        buffer.p1Alt1(message.controlKey.toInt())
    }
}
