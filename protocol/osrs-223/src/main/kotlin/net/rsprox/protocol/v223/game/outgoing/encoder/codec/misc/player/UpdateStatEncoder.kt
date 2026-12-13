package net.rsprox.protocol.v223.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStat
import net.rsprox.protocol.v223.game.outgoing.decoder.prot.GameServerProt

internal class UpdateStatEncoder : MessageEncoder<GameServerProt, UpdateStat> {
    override val prot: GameServerProt = GameServerProt.UPDATE_STAT

    override fun encode(
        buffer: JagByteBuf,
        message: UpdateStat,
    ) {
        buffer.p4(message.experience)
        buffer.p1Alt3(message.currentLevel)
        buffer.p1Alt3(message.stat)
    }
}
