package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.account.UpdateDob
import net.rsprox.protocol.toInt

@Consistent
public class UpdateDobEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateDob> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateDob,
    ) {
        buffer.p3(message.dateOfBirth)
        buffer.p1(message.verified.toInt())
    }
}
