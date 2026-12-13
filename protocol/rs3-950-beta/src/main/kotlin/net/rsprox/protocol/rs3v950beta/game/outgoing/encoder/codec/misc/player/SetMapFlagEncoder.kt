package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetMapFlag
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class SetMapFlagEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SetMapFlag> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetMapFlag,
    ) {
        buffer.p4Alt2(message.targetId)
        buffer.p1Alt3(message.targetType)
        buffer.p1Alt3(message.destinationLocalZ)
        buffer.p1Alt1(message.targetLocalZ)
        buffer.p1Alt1(message.destinationLocalX)
        buffer.p1(message.targetLocalX)
        buffer.p1Alt2(message.destinationLevel)
    }
}
