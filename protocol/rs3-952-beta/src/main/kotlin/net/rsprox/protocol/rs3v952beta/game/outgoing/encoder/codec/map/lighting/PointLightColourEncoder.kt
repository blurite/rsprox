package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.lighting

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightColour
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class PointLightColourEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, PointLightColour> {
    override fun encode(
        buffer: JagByteBuf,
        message: PointLightColour,
    ) {
        buffer.p4Alt2(message.colour)
        buffer.p2(message.duration)
        buffer.p2Alt3(message.id)
    }
}
