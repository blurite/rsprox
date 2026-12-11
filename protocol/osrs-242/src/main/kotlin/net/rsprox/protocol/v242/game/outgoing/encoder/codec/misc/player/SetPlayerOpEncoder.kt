package net.rsprox.protocol.v242.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.SetPlayerOp
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt

internal class SetPlayerOpEncoder : MessageEncoder<GameServerProt, SetPlayerOp> {
    override val prot: GameServerProt = GameServerProt.SET_PLAYER_OP

    override fun encode(
        buffer: JagByteBuf,
        message: SetPlayerOp,
    ) {
        buffer.p1Alt3(message.priority.toInt())
        buffer.p1Alt2(message.id)
        buffer.pjstr(message.op ?: "null")
    }
}
