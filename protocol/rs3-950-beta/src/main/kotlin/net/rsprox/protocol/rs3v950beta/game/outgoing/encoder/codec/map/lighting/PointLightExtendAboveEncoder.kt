package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.map.lighting

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightExtendAbove
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class PointLightExtendAboveEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, PointLightExtendAbove> {
    override fun encode(
        buffer: JagByteBuf,
        message: PointLightExtendAbove,
    ) {
        buffer.p1(message.mode)
        buffer.p2Alt3(message.id)
    }
}
