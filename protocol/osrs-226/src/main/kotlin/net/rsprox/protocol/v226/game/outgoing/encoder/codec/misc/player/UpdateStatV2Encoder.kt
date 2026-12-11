package net.rsprox.protocol.v226.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStatV2
import net.rsprox.protocol.v226.game.outgoing.decoder.prot.GameServerProt

internal class UpdateStatV2Encoder : MessageEncoder<GameServerProt, UpdateStatV2> {
    override val prot: GameServerProt = GameServerProt.UPDATE_STAT_V2

    override fun encode(
        buffer: JagByteBuf,
        message: UpdateStatV2,
    ) {
        buffer.p1(message.stat)
        buffer.p4Alt2(message.experience)
        buffer.p1(message.invisibleBoostedLevel)
        buffer.p1Alt2(message.currentLevel)
    }
}
