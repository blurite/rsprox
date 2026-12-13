package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateIgnorelist

@Consistent
public class UpdateIgnorelistEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateIgnorelist> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateIgnorelist,
    ) {
        for (entry in message.ignores) {
            buffer.p1(entry.flags)
            buffer.pStringCp1252(entry.name)
            buffer.pStringCp1252(entry.previousName)
            buffer.pStringCp1252(entry.note)
        }
    }
}
