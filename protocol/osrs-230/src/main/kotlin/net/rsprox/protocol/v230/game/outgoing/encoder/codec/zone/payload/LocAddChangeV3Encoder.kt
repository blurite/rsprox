package net.rsprox.protocol.v230.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV3
import net.rsprox.protocol.v230.game.outgoing.decoder.prot.GameServerProt

internal class LocAddChangeV3Encoder : MessageEncoder<GameServerProt, LocAddChangeV3> {
    override val prot: GameServerProt = GameServerProt.LOC_ADD_CHANGE_V3

    override fun encode(
        buffer: JagByteBuf,
        message: LocAddChangeV3,
    ) {
        buffer.p1Alt2(message.opFlags.value)
        val options = message.ops.orEmpty()
        require(options.size <= UByte.MAX_VALUE.toInt()) { "Too many location option overrides" }
        buffer.p1Alt2(options.size)
        for ((index, text) in options) {
            buffer.p1Alt2(index.toInt())
            buffer.pjstr(text)
        }
        buffer.p2Alt2(message.id)
        buffer.p1Alt2(message.locPropertiesPacked)
        buffer.p1Alt2(message.coordInZonePacked)
    }
}
