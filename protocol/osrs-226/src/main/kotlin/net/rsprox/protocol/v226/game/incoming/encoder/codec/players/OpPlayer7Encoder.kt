package net.rsprox.protocol.v226.game.incoming.encoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.players.OpPlayer
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v226.game.incoming.decoder.prot.GameClientProt

internal class OpPlayer7Encoder : MessageEncoder<GameClientProt, OpPlayer> {
    override val prot: GameClientProt = GameClientProt.OPPLAYER7

    override fun encode(
        buffer: JagByteBuf,
        message: OpPlayer,
    ) {
        require(message.op == 7) { "OPPLAYER7 requires op 7" }
        buffer.p2Alt1(message.index)
        buffer.p1Alt3(message.controlKey.toInt())
    }
}
