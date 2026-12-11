package net.rsprox.protocol.v233.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjUncustomise
import net.rsprox.protocol.v233.game.outgoing.decoder.prot.GameServerProt

internal class ObjUncustomiseEncoder : MessageEncoder<GameServerProt, ObjUncustomise> {
    override val prot: GameServerProt = GameServerProt.OBJ_UNCUSTOMISE

    override fun encode(
        buffer: JagByteBuf,
        message: ObjUncustomise,
    ) {
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p2Alt2(message.id)
        buffer.p4Alt3(message.quantity)
    }
}
