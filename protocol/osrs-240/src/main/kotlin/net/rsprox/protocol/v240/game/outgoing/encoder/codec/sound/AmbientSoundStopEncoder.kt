package net.rsprox.protocol.v240.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.sound.AmbientSoundStop
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v240.game.outgoing.decoder.prot.GameServerProt

internal class AmbientSoundStopEncoder : MessageEncoder<GameServerProt, AmbientSoundStop> {
    override val prot: GameServerProt = GameServerProt.AMBIENTSOUND_STOP

    override fun encode(
        buffer: JagByteBuf,
        message: AmbientSoundStop,
    ) {
        buffer.p1Alt3(message.fade.toInt())
    }
}
