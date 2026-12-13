package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.lighting

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightShadow
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class PointLightShadowEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, PointLightShadow> {
    override fun encode(
        buffer: JagByteBuf,
        message: PointLightShadow,
    ) {
        buffer.p1(message.encodedControl)
        buffer.p2Alt2(message.id)
    }
}
