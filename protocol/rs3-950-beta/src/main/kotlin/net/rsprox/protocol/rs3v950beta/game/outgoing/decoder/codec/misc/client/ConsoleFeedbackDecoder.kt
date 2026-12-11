package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ConsoleFeedback
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class ConsoleFeedbackDecoder : ProxyMessageDecoder<ConsoleFeedback> {
    override val prot: ClientProt = GameServerProt.CONSOLE_FEEDBACK

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ConsoleFeedback {
        val unusedText = buffer.gStringCp1252()
        val prefix = buffer.gStringCp1252()
        val totalMatches = buffer.g4()
        val resultCount = buffer.g2()
        val results = mutableListOf<String>()
        for (index in 0 until resultCount) {
            val result = buffer.gStringCp1252()
            results += result // Retain the transmitted terminator as well as nonempty results.
            if (result.isEmpty()) break
        }
        return ConsoleFeedback(unusedText, prefix, totalMatches, resultCount, results)
    }
}
