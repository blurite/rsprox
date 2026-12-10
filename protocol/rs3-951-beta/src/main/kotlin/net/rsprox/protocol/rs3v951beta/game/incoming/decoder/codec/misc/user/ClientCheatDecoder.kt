package net.rsprox.protocol.rs3v951beta.game.incoming.decoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.ClientCheat
import net.rsprox.protocol.rs3v951beta.buffer.readNativeString
import net.rsprox.protocol.session.Session

@Consistent
internal class ClientCheatDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ClientCheat> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ClientCheat {
        val flagA = buffer.g1()
        val flagB = buffer.g1()
        val command = buffer.readNativeString()
        return ClientCheat(
            flagA,
            flagB,
            command,
        )
    }
}
