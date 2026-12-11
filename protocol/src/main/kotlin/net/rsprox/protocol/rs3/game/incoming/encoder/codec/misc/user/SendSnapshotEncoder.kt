package net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.SendSnapshot

@Consistent
public class SendSnapshotEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, SendSnapshot> {
    override fun encode(
        buffer: JagByteBuf,
        message: SendSnapshot,
    ) {
        buffer.pStringCp1252(message.name)
        buffer.p1(message.categoryIndex)
        buffer.p1(message.includeImage)
        buffer.pStringCp1252(message.description)
    }
}
