package net.rsprox.protocol.v242.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV4
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt

internal class LocAddChangeV4Encoder : MessageEncoder<GameServerProt, LocAddChangeV4> {
    override val prot: GameServerProt = GameServerProt.LOC_ADD_CHANGE_V4

    override fun encode(
        buffer: JagByteBuf,
        message: LocAddChangeV4,
    ) {
        buffer.p1Alt2(message.coordInZonePacked)
        buffer.p1Alt2(message.opFlags.value)
        val options = message.ops.orEmpty()
        require(options.size <= UByte.MAX_VALUE.toInt()) { "Too many location option overrides" }
        buffer.p1(options.size)
        for ((index, text) in options) {
            buffer.p1(index.toInt())
            buffer.pjstr(text)
        }
        buffer.p3Alt2(message.id)
        buffer.p1Alt3(message.locPropertiesPacked)
    }
}
