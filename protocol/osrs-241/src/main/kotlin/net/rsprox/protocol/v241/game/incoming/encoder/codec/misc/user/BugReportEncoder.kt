package net.rsprox.protocol.v241.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.BugReport
import net.rsprox.protocol.v241.game.incoming.decoder.prot.GameClientProt

internal class BugReportEncoder : MessageEncoder<GameClientProt, BugReport> {
    override val prot: GameClientProt = GameClientProt.BUG_REPORT

    override fun encode(
        buffer: JagByteBuf,
        message: BugReport,
    ) {
        require(message.description.length <= 500 && message.instructions.length <= 500) {
            "Bug report field exceeds 500 characters"
        }
        buffer.pjstr(message.instructions)
        buffer.p1Alt2(message.type)
        buffer.pjstr(message.description)
    }
}
