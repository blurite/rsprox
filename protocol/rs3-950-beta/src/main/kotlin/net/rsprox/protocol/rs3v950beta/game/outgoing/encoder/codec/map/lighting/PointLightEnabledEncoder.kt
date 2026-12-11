package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.map.lighting

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightEnabled
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class PointLightEnabledEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, PointLightEnabled> {
    override fun encode(
        buffer: JagByteBuf,
        message: PointLightEnabled,
    ) {
        buffer.p1(message.encodedControl)
        buffer.p2Alt2(message.id)
    }
}
