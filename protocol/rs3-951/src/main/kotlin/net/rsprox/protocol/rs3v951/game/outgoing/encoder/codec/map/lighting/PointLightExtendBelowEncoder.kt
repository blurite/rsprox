package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.map.lighting

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightExtendBelow
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class PointLightExtendBelowEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, PointLightExtendBelow> {
    override fun encode(
        buffer: JagByteBuf,
        message: PointLightExtendBelow,
    ) {
        buffer.p2Alt2(message.id)
        buffer.p1Alt2(message.mode)
    }
}
