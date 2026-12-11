package net.rsprox.protocol.v223.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.npcs.ExamineNpc
import net.rsprox.protocol.v223.game.incoming.decoder.prot.GameClientProt

internal class ExamineNpcEncoder : MessageEncoder<GameClientProt, ExamineNpc> {
    override val prot: GameClientProt = GameClientProt.EXAMINE_NPC

    override fun encode(
        buffer: JagByteBuf,
        message: ExamineNpc,
    ) {
        buffer.p2Alt3(message.id)
    }
}
