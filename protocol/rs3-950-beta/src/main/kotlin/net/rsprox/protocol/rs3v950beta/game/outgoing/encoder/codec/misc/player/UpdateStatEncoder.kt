package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.UpdateStat
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class UpdateStatEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, UpdateStat> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateStat,
    ) {
        buffer.p1Alt3(message.skillId)
        buffer.p4Alt3(message.xp)
        buffer.p1Alt1(message.level)
    }
}
