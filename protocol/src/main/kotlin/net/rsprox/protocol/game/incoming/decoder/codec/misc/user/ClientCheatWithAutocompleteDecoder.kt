package net.rsprox.protocol.game.incoming.decoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.misc.user.ClientCheat
import net.rsprox.protocol.session.Session

@Consistent
public class ClientCheatWithAutocompleteDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ClientCheat> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ClientCheat {
        val command = buffer.gjstr()
        val autocomplete =
            if (!buffer.isReadable) {
                null
            } else {
                buffer.g1() == 1
            }
        return ClientCheat(
            command,
            autocomplete,
        )
    }
}
