package net.rsprox.protocol.v243.game.incoming.encoder.codec.resumed

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.resumed.ResumePauseButton
import net.rsprox.protocol.v243.game.incoming.decoder.prot.GameClientProt

internal class ResumePauseButtonEncoder : MessageEncoder<GameClientProt, ResumePauseButton> {
    override val prot: GameClientProt = GameClientProt.RESUME_PAUSEBUTTON

    override fun encode(
        buffer: JagByteBuf,
        message: ResumePauseButton,
    ) {
        buffer.p4Alt1(message.combinedId)
        buffer.p2Alt3(message.sub)
    }
}
