package net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjCustomiseSpecificV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt

internal class ObjCustomiseSpecificV2Encoder : MessageEncoder<GameServerProt, ObjCustomiseSpecificV2> {
    override val prot: GameServerProt = GameServerProt.OBJ_CUSTOMISE_SPECIFIC_V2

    override fun encode(
        buffer: JagByteBuf,
        message: ObjCustomiseSpecificV2,
    ) {
        buffer.p2Alt2(message.id)
        buffer.p4(message.coordGrid.packed)
        require(
            message.recolours.size <= UByte.MAX_VALUE.toInt() && message.retextures.size <= UByte.MAX_VALUE.toInt(),
        ) {
            "Too many item replacements"
        }
        buffer.p1(message.recolours.size)
        for ((index, value) in message.recolours) {
            buffer.p1Alt1(index)
            buffer.p2(value)
        }
        buffer.p1((message.colour != null).toInt())
        message.colour?.let { buffer.p2Alt1(it) }
        buffer.p2Alt3(message.model)
        buffer.p4(message.quantity)
        buffer.p1(message.retextures.size)
        for ((index, value) in message.retextures) {
            buffer.p1Alt3(index)
            buffer.p2(value)
        }
    }
}
