package net.rsprox.protocol.v242.game.incoming.encoder.codec.worldentities

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntity6
import net.rsprox.protocol.v242.game.incoming.decoder.prot.GameClientProt

internal class OpWorldEntity6Encoder : MessageEncoder<GameClientProt, OpWorldEntity6> {
    override val prot: GameClientProt = GameClientProt.OPWORLDENTITY6

    override fun encode(
        buffer: JagByteBuf,
        message: OpWorldEntity6,
    ) {
        buffer.p2Alt2(message.id)
    }
}
