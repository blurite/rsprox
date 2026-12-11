package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ExecuteClientCheat
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class ExecuteClientCheatDecoder : ProxyMessageDecoder<ExecuteClientCheat> {
    override val prot: ClientProt = GameServerProt.EXECUTE_CLIENT_CHEAT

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
