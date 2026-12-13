package net.rsprox.protocol.rs3.game.incoming.encoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.account.SendEmailValidationCode

@Consistent
public class SendEmailValidationCodeEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, SendEmailValidationCode> {
    override fun encode(
        buffer: JagByteBuf,
        message: SendEmailValidationCode,
    ) {
        buffer.pStringCp1252(message.code)
    }
}
