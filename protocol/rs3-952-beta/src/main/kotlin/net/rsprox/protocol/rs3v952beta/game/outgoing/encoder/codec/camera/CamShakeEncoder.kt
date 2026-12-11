package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamShake
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class CamShakeEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, CamShake> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamShake,
    ) {
        buffer.p2(message.duration)
        buffer.p1(message.sineAmplitude)
        buffer.p1Alt2(message.frequency)
        buffer.p1Alt3(message.axis)
        buffer.p1Alt3(message.randomAmplitude)
    }
}
