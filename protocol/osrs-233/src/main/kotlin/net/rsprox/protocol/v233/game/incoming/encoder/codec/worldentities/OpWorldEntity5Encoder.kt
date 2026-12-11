package net.rsprox.protocol.v233.game.incoming.encoder.codec.worldentities

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntity
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v233.game.incoming.decoder.prot.GameClientProt

internal class OpWorldEntity5Encoder : MessageEncoder<GameClientProt, OpWorldEntity> {
    override val prot: GameClientProt = GameClientProt.OPWORLDENTITY5

    override fun encode(
        buffer: JagByteBuf,
        message: OpWorldEntity,
    ) {
        require(message.op == 5) { "OPWORLDENTITY5 requires op 5" }
        buffer.p2Alt3(message.index)
        buffer.p1Alt2(message.controlKey.toInt())
    }
}
