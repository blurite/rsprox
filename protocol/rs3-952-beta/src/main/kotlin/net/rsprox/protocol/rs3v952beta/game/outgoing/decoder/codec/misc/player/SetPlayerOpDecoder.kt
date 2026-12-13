package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.unsignedShortOrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetPlayerOp
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class SetPlayerOpDecoder : ProxyMessageDecoder<SetPlayerOp> {
    override val prot: ClientProt = GameServerProt.SET_PLAYER_OP

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SetPlayerOp {
        val text = buffer.gjstr()
        val cursor = buffer.g2Alt1().unsignedShortOrMinusOne()
        val priorityByte = buffer.g1()
        val priority = priorityByte == 0
        val slot = buffer.g1Alt3() - 1
        return SetPlayerOp(
            slot,
            priority,
            text,
            cursor,
            priorityByte,
        )
    }
}
