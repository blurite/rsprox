package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamShake
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class CamShakeEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, CamShake> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamShake,
    ) {
        buffer.p1(message.frequency)
        buffer.p1Alt1(message.axis)
        buffer.p1Alt3(message.sineAmplitude)
        buffer.p2Alt1(message.duration)
        buffer.p1Alt1(message.randomAmplitude)
    }
}
