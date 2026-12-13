package net.rsprox.protocol.v237.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocDel
import net.rsprox.protocol.v237.game.outgoing.decoder.prot.GameServerProt

internal class LocDelEncoder : MessageEncoder<GameServerProt, LocDel> {
    override val prot: GameServerProt = GameServerProt.LOC_DEL

    override fun encode(
        buffer: JagByteBuf,
        message: LocDel,
    ) {
        buffer.p1Alt1(message.coordInZonePacked)
        buffer.p1Alt3(message.locPropertiesPacked)
    }
}
