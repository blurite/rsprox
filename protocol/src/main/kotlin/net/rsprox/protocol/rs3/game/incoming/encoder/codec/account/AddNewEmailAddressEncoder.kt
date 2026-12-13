package net.rsprox.protocol.rs3.game.incoming.encoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.account.AddNewEmailAddress

@Consistent
public class AddNewEmailAddressEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, AddNewEmailAddress> {
    override fun encode(
        buffer: JagByteBuf,
        message: AddNewEmailAddress,
    ) {
        buffer.pStringCp1252(message.email)
        buffer.p1(message.flags)
    }
}
