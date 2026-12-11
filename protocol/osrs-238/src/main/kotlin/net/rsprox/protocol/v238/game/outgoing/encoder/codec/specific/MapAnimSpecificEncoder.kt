package net.rsprox.protocol.v238.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.MapAnimSpecific
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt

internal class MapAnimSpecificEncoder : MessageEncoder<GameServerProt, MapAnimSpecific> {
    override val prot: GameServerProt = GameServerProt.MAP_ANIM_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: MapAnimSpecific,
    ) {
        buffer.p2(message.id)
        buffer.p2Alt3(message.delay)
        buffer.p1Alt3(message.height)
        buffer.p3Alt2(message.coordInBuildArea.packedMedium)
    }
}
