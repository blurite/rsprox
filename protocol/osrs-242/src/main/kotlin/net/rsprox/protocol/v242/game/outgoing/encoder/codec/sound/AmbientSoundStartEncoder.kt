package net.rsprox.protocol.v242.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.sound.AmbientSoundStart
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt

internal class AmbientSoundStartEncoder : MessageEncoder<GameServerProt, AmbientSoundStart> {
    override val prot: GameServerProt = GameServerProt.AMBIENTSOUND_START

    override fun encode(
        buffer: JagByteBuf,
        message: AmbientSoundStart,
    ) {
        buffer.p1Alt2(message.fade.toInt())
        buffer.p2Alt2(message.id)
    }
}
