package net.rsprox.protocol.v233.game.incoming.encoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.players.OpPlayer
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v233.game.incoming.decoder.prot.GameClientProt

internal class OpPlayer5Encoder : MessageEncoder<GameClientProt, OpPlayer> {
    override val prot: GameClientProt = GameClientProt.OPPLAYER5

    override fun encode(
        buffer: JagByteBuf,
        message: OpPlayer,
    ) {
        require(message.op == 5) { "OPPLAYER5 requires op 5" }
        buffer.p2Alt3(message.index)
        buffer.p1Alt2(message.controlKey.toInt())
    }
}
