package net.rsprox.protocol.v235.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.ExamineLoc
import net.rsprox.protocol.v235.game.incoming.decoder.prot.GameClientProt

internal class ExamineLocEncoder : MessageEncoder<GameClientProt, ExamineLoc> {
    override val prot: GameClientProt = GameClientProt.EXAMINE_LOC

    override fun encode(
        buffer: JagByteBuf,
        message: ExamineLoc,
    ) {
        buffer.p2Alt3(message.id)
    }
}
