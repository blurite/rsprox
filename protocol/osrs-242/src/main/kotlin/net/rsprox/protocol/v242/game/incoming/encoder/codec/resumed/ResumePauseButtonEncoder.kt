package net.rsprox.protocol.v242.game.incoming.encoder.codec.resumed

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.resumed.ResumePauseButton
import net.rsprox.protocol.v242.game.incoming.decoder.prot.GameClientProt

internal class ResumePauseButtonEncoder : MessageEncoder<GameClientProt, ResumePauseButton> {
    override val prot: GameClientProt = GameClientProt.RESUME_PAUSEBUTTON

    override fun encode(
        buffer: JagByteBuf,
        message: ResumePauseButton,
    ) {
        buffer.p2Alt2(message.sub)
        buffer.p4Alt3(message.combinedId)
    }
}
