package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.g2OrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetMoveAction
import net.rsprox.protocol.session.Session

@Consistent
public class SetMoveActionDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<SetMoveAction> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SetMoveAction {
        val length = buffer.readableBytes()
        require(length == 0 || length in 2..255) { "Invalid move-action payload length: $length" }
        val action = if (length >= 3) buffer.gjstr() else null
        val cursor = if (length == 0) -1 else buffer.g2OrMinusOne()
        return SetMoveAction(
            action,
            cursor,
        )
    }
}
