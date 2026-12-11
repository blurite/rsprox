package net.rsprox.protocol.rs3v952beta.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.BugReport
import net.rsprox.protocol.rs3v952beta.game.incoming.decoder.prot.GameClientProt

internal class BugReportEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, BugReport> {
    override fun encode(
        buffer: JagByteBuf,
        message: BugReport,
    ) {
        buffer.p1Alt3(message.reportCategory)
        buffer.pStringCp1252(message.summary, versioned = true)
        buffer.pStringCp1252(message.details, versioned = true)
    }
}
