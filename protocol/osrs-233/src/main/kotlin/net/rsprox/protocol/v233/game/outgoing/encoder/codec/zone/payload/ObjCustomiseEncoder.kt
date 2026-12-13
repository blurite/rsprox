package net.rsprox.protocol.v233.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjCustomise
import net.rsprox.protocol.v233.game.outgoing.decoder.prot.GameServerProt

internal class ObjCustomiseEncoder : MessageEncoder<GameServerProt, ObjCustomise> {
    override val prot: GameServerProt = GameServerProt.OBJ_CUSTOMISE

    override fun encode(
        buffer: JagByteBuf,
        message: ObjCustomise,
    ) {
        buffer.p2Alt1(message.recolIndex)
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p2(message.recol)
        buffer.p4Alt2(message.quantity)
        buffer.p2Alt1(message.id)
        buffer.p2Alt1(message.model)
        buffer.p2Alt3(message.retexIndex)
        buffer.p2(message.retex)
    }
}
