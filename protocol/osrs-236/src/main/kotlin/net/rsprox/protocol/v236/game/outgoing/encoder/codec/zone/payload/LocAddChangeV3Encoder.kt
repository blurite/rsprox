package net.rsprox.protocol.v236.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV3
import net.rsprox.protocol.v236.game.outgoing.decoder.prot.GameServerProt

internal class LocAddChangeV3Encoder : MessageEncoder<GameServerProt, LocAddChangeV3> {
    override val prot: GameServerProt = GameServerProt.LOC_ADD_CHANGE_V3

    override fun encode(
        buffer: JagByteBuf,
        message: LocAddChangeV3,
    ) {
        buffer.p1Alt1(message.opFlags.value)
        buffer.p1Alt1(message.locPropertiesPacked)
        val options = message.ops.orEmpty()
        require(options.size <= UByte.MAX_VALUE.toInt()) { "Too many location option overrides" }
        buffer.p1Alt3(options.size)
        for ((index, text) in options) {
            buffer.p1(index.toInt())
            buffer.pjstr(text)
        }
        buffer.p1(message.coordInZonePacked)
        buffer.p2Alt1(message.id)
    }
}
