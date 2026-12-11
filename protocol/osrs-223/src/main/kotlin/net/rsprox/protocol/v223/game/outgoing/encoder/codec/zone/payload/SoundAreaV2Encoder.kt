package net.rsprox.protocol.v223.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.SoundAreaV2
import net.rsprox.protocol.v223.game.outgoing.decoder.prot.GameServerProt

internal class SoundAreaV2Encoder : MessageEncoder<GameServerProt, SoundAreaV2> {
    override val prot: GameServerProt = GameServerProt.SOUND_AREA_V2

    override fun encode(
        buffer: JagByteBuf,
        message: SoundAreaV2,
    ) {
        buffer.p1Alt1(message.loops)
        buffer.p1Alt3(message.radius)
        buffer.p1Alt3(message.delay)
        buffer.p1Alt1(message.coordInZonePacked)
        buffer.p1Alt1(message.size)
        buffer.p2Alt1(message.id)
    }
}
