package net.rsprox.protocol.v242.game.incoming.encoder.codec.worldentities

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntity
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v242.game.incoming.decoder.prot.GameClientProt

internal class OpWorldEntity4Encoder : MessageEncoder<GameClientProt, OpWorldEntity> {
    override val prot: GameClientProt = GameClientProt.OPWORLDENTITY4

    override fun encode(
        buffer: JagByteBuf,
        message: OpWorldEntity,
    ) {
        require(message.op == 4) { "OPWORLDENTITY4 requires op 4" }
        buffer.p1Alt2(message.controlKey.toInt())
        buffer.p2Alt1(message.index)
    }
}
