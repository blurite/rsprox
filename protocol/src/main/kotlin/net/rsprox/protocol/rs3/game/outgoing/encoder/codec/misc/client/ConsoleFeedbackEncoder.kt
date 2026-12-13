package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ConsoleFeedback

@Consistent
public class ConsoleFeedbackEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ConsoleFeedback> {
    override fun encode(
        buffer: JagByteBuf,
        message: ConsoleFeedback,
    ) {
        buffer.pStringCp1252(message.unusedText)
        buffer.pStringCp1252(message.prefix)
        buffer.p4(message.totalMatches)
        buffer.p2(message.resultCount)
        for (result in message.results) {
            buffer.pStringCp1252(result)
        }
    }
}
