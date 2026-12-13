package net.rsprox.protocol.rs3v951.game.incoming.encoder.codec.dialog

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePauseButton
import net.rsprox.protocol.rs3v951.game.incoming.decoder.prot.GameClientProt

internal class ResumePauseButtonEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, ResumePauseButton> {
    override fun encode(
        buffer: JagByteBuf,
        message: ResumePauseButton,
    ) {
        buffer.p2Alt2(message.sub)
        buffer.p4(message.combinedId)
    }
}
