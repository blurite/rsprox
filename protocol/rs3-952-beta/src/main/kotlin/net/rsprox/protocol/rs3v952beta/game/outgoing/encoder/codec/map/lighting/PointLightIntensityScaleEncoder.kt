package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.lighting

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightIntensityScale
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class PointLightIntensityScaleEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, PointLightIntensityScale> {
    override fun encode(
        buffer: JagByteBuf,
        message: PointLightIntensityScale,
    ) {
        buffer.p1Alt2(message.intensity)
        buffer.p2Alt3(message.id)
        buffer.p2Alt2(message.duration)
    }
}
