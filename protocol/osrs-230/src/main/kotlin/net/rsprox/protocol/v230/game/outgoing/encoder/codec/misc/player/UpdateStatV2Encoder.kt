package net.rsprox.protocol.v230.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStatV2
import net.rsprox.protocol.v230.game.outgoing.decoder.prot.GameServerProt

internal class UpdateStatV2Encoder : MessageEncoder<GameServerProt, UpdateStatV2> {
    override val prot: GameServerProt = GameServerProt.UPDATE_STAT_V2

    override fun encode(
        buffer: JagByteBuf,
        message: UpdateStatV2,
    ) {
        buffer.p4Alt3(message.experience)
        buffer.p1Alt1(message.currentLevel)
        buffer.p1Alt1(message.stat)
        buffer.p1Alt2(message.invisibleBoostedLevel)
    }
}
