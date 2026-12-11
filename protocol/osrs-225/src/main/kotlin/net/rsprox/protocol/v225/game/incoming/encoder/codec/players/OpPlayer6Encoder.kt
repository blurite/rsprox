package net.rsprox.protocol.v225.game.incoming.encoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.players.OpPlayer
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v225.game.incoming.decoder.prot.GameClientProt

internal class OpPlayer6Encoder : MessageEncoder<GameClientProt, OpPlayer> {
    override val prot: GameClientProt = GameClientProt.OPPLAYER6

    override fun encode(
        buffer: JagByteBuf,
        message: OpPlayer,
    ) {
        require(message.op == 6) { "OPPLAYER6 requires op 6" }
        buffer.p2Alt3(message.index)
        buffer.p1Alt1(message.controlKey.toInt())
    }
}
