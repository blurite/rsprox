package net.rsprox.protocol.v234.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAnim
import net.rsprox.protocol.v234.game.outgoing.decoder.prot.GameServerProt

internal class LocAnimEncoder : MessageEncoder<GameServerProt, LocAnim> {
    override val prot: GameServerProt = GameServerProt.LOC_ANIM

    override fun encode(
        buffer: JagByteBuf,
        message: LocAnim,
    ) {
        buffer.p2Alt3(message.id)
        buffer.p1Alt1(message.locPropertiesPacked)
        buffer.p1Alt2(message.coordInZonePacked)
    }
}
