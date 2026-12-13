package net.rsprox.protocol.v228.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjUncustomise
import net.rsprox.protocol.v228.game.outgoing.decoder.prot.GameServerProt

internal class ObjUncustomiseEncoder : MessageEncoder<GameServerProt, ObjUncustomise> {
    override val prot: GameServerProt = GameServerProt.OBJ_UNCUSTOMISE

    override fun encode(
        buffer: JagByteBuf,
        message: ObjUncustomise,
    ) {
        buffer.p2Alt1(message.id)
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p4Alt1(message.quantity)
    }
}
