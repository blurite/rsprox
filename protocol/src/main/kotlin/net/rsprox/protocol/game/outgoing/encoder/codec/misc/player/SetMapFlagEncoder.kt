package net.rsprox.protocol.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.SetMapFlag

@Consistent
public class SetMapFlagEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SetMapFlag> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetMapFlag,
    ) {
        buffer.p1(message.xInBuildArea)
        buffer.p1(message.zInBuildArea)
    }
}
