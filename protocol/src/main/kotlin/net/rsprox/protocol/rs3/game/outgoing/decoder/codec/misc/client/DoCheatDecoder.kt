package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.DoCheat
import net.rsprox.protocol.session.Session

@Consistent
public class DoCheatDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<DoCheat> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): DoCheat {
        val command = buffer.gStringCp1252()
        return DoCheat(command)
    }
}
