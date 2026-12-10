package net.rsprox.protocol.rs3v952beta.game.incoming.decoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.account.ChangeEmailAddress
import net.rsprox.protocol.session.Session

@Consistent
internal class ChangeEmailAddressDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ChangeEmailAddress> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ChangeEmailAddress {
        val newEmail = buffer.gStringCp1252()
        val oldEmail = buffer.gStringCp1252()
        return ChangeEmailAddress(
            newEmail,
            oldEmail,
        )
    }
}
