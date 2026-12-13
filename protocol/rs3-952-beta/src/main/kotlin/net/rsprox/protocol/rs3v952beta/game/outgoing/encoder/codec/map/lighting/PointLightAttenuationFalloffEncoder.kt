package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.lighting

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightAttenuationFalloff
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class PointLightAttenuationFalloffEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, PointLightAttenuationFalloff> {
    override fun encode(
        buffer: JagByteBuf,
        message: PointLightAttenuationFalloff,
    ) {
        buffer.p2(message.id)
        buffer.p2Alt3(message.falloff)
    }
}
