package net.rsprox.protocol.v241.game.incoming.encoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.players.OpPlayer
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v241.game.incoming.decoder.prot.GameClientProt

internal class OpPlayer4Encoder : MessageEncoder<GameClientProt, OpPlayer> {
    override val prot: GameClientProt = GameClientProt.OPPLAYER4

    override fun encode(
        buffer: JagByteBuf,
        message: OpPlayer,
    ) {
        require(message.op == 4) { "OPPLAYER4 requires op 4" }
        buffer.p2Alt3(message.index)
        buffer.p1Alt3(message.controlKey.toInt())
    }
}
