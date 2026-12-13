package net.rsprox.protocol.v231.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.MapAnimSpecific
import net.rsprox.protocol.v231.game.outgoing.decoder.prot.GameServerProt

internal class MapAnimSpecificEncoder : MessageEncoder<GameServerProt, MapAnimSpecific> {
    override val prot: GameServerProt = GameServerProt.MAP_ANIM_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: MapAnimSpecific,
    ) {
        buffer.p3Alt2(message.coordInBuildArea.packedMedium)
        buffer.p2Alt1(message.id)
        buffer.p1Alt1(message.height)
        buffer.p2Alt2(message.delay)
    }
}
