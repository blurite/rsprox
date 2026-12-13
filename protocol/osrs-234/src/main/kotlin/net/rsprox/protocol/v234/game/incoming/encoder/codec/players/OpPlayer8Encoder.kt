package net.rsprox.protocol.v234.game.incoming.encoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.players.OpPlayer
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v234.game.incoming.decoder.prot.GameClientProt

internal class OpPlayer8Encoder : MessageEncoder<GameClientProt, OpPlayer> {
    override val prot: GameClientProt = GameClientProt.OPPLAYER8

    override fun encode(
        buffer: JagByteBuf,
        message: OpPlayer,
    ) {
        require(message.op == 8) { "OPPLAYER8 requires op 8" }
        buffer.p2Alt3(message.index)
        buffer.p1Alt3(message.controlKey.toInt())
    }
}
