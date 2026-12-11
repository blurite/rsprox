package net.rsprox.protocol.v241.game.incoming.encoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.players.OpPlayer
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v241.game.incoming.decoder.prot.GameClientProt

internal class OpPlayer3Encoder : MessageEncoder<GameClientProt, OpPlayer> {
    override val prot: GameClientProt = GameClientProt.OPPLAYER3

    override fun encode(
        buffer: JagByteBuf,
        message: OpPlayer,
    ) {
        require(message.op == 3) { "OPPLAYER3 requires op 3" }
        buffer.p1Alt1(message.controlKey.toInt())
        buffer.p2Alt2(message.index)
    }
}
