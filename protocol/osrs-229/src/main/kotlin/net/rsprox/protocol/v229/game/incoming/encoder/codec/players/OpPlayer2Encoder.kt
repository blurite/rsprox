package net.rsprox.protocol.v229.game.incoming.encoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.players.OpPlayer
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v229.game.incoming.decoder.prot.GameClientProt

internal class OpPlayer2Encoder : MessageEncoder<GameClientProt, OpPlayer> {
    override val prot: GameClientProt = GameClientProt.OPPLAYER2

    override fun encode(
        buffer: JagByteBuf,
        message: OpPlayer,
    ) {
        require(message.op == 2) { "OPPLAYER2 requires op 2" }
        buffer.p2Alt3(message.index)
        buffer.p1Alt1(message.controlKey.toInt())
    }
}
