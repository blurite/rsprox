package net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.unsignedShortOrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetPlayerOp
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class SetPlayerOpDecoder : ProxyMessageDecoder<SetPlayerOp> {
    override val prot: ClientProt = GameServerProt.SET_PLAYER_OP

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SetPlayerOp {
        val priorityByte = buffer.g1()
        val priority = priorityByte == 0x80
        val text = buffer.gjstr()
        val slot = buffer.g1Alt2() - 1
        val cursor = buffer.g2Alt2().unsignedShortOrMinusOne()
        return SetPlayerOp(
            slot,
            priority,
            text,
            cursor,
            priorityByte,
        )
    }
}
