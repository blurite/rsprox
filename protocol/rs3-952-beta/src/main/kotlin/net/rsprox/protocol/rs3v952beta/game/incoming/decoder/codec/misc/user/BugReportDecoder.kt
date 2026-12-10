package net.rsprox.protocol.rs3v952beta.game.incoming.decoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.BugReport
import net.rsprox.protocol.session.Session

internal class BugReportDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<BugReport> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): BugReport {
        val reportCategory = buffer.g1Alt3()
        val summary = buffer.gStringCp1252(versioned = true)
        val details = buffer.gStringCp1252(versioned = true)
        return BugReport(
            reportCategory,
            details,
            summary,
        )
    }
}
