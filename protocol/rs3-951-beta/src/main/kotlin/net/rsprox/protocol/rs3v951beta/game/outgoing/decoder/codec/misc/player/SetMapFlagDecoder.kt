package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetMapFlag
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class SetMapFlagDecoder : ProxyMessageDecoder<SetMapFlag> {
    override val prot: ClientProt = GameServerProt.SET_MAP_FLAG

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SetMapFlag {
        val targetId = buffer.g4Alt1()
        val targetLocalZ = buffer.g1()
        val targetType = buffer.g1sAlt1()
        val targetLocalX = buffer.g1Alt1()
        val destinationLocalZ = buffer.g1Alt3()
        val destinationLevel = buffer.g1Alt3()
        val destinationLocalX = buffer.g1()
        return SetMapFlag(
            targetLocalX,
            targetType,
            destinationLevel,
            destinationLocalZ,
            targetId,
            destinationLocalX,
            targetLocalZ,
        )
    }
}
