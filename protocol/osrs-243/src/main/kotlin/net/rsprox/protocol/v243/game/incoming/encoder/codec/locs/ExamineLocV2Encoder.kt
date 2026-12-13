package net.rsprox.protocol.v243.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.ExamineLocV2
import net.rsprox.protocol.v243.game.incoming.decoder.prot.GameClientProt

internal class ExamineLocV2Encoder : MessageEncoder<GameClientProt, ExamineLocV2> {
    override val prot: GameClientProt = GameClientProt.EXAMINE_LOC_V2

    override fun encode(
        buffer: JagByteBuf,
        message: ExamineLocV2,
    ) {
        buffer.p3Alt2(message.id)
    }
}
