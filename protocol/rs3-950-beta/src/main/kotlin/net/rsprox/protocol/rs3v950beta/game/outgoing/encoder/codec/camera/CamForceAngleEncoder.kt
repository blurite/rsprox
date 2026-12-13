package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamForceAngle
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class CamForceAngleEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, CamForceAngle> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamForceAngle,
    ) {
        buffer.p2Alt1(message.pitch)
        buffer.p2Alt3(message.yaw)
    }
}
