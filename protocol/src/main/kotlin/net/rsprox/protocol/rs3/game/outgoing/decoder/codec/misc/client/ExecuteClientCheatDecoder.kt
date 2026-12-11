package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ExecuteClientCheat
import net.rsprox.protocol.session.Session

@Consistent
public class ExecuteClientCheatDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ExecuteClientCheat> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ExecuteClientCheat {
        val command = buffer.g2()
        return ExecuteClientCheat(
            command,
        )
    }
}
