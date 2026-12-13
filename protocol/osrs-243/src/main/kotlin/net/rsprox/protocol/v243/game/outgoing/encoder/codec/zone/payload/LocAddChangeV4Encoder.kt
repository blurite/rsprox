package net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV4
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt

internal class LocAddChangeV4Encoder : MessageEncoder<GameServerProt, LocAddChangeV4> {
    override val prot: GameServerProt = GameServerProt.LOC_ADD_CHANGE_V4

    override fun encode(
        buffer: JagByteBuf,
        message: LocAddChangeV4,
    ) {
        buffer.p1Alt1(message.locPropertiesPacked)
        buffer.p1Alt3(message.coordInZonePacked)
        val options = message.ops.orEmpty()
        require(options.size <= UByte.MAX_VALUE.toInt()) { "Too many location option overrides" }
        buffer.p1Alt2(options.size)
        for ((index, text) in options) {
            buffer.p1Alt3(index.toInt())
            buffer.pjstr(text)
        }
        buffer.p1Alt2(message.opFlags.value)
        buffer.p3(message.id)
    }
}
