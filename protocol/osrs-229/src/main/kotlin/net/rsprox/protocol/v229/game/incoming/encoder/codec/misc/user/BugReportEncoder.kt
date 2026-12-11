package net.rsprox.protocol.v229.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.BugReport
import net.rsprox.protocol.v229.game.incoming.decoder.prot.GameClientProt

internal class BugReportEncoder : MessageEncoder<GameClientProt, BugReport> {
    override val prot: GameClientProt = GameClientProt.BUG_REPORT

    override fun encode(
        buffer: JagByteBuf,
        message: BugReport,
    ) {
        buffer.p1Alt3(message.type)
        buffer.pjstr(message.description)
        buffer.pjstr(message.instructions)
    }
}
