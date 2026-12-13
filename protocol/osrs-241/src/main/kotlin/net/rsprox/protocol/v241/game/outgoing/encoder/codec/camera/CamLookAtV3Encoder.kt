package net.rsprox.protocol.v241.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamLookAtV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v241.game.outgoing.decoder.prot.GameServerProt

internal class CamLookAtV3Encoder : MessageEncoder<GameServerProt, CamLookAtV3> {
    override val prot: GameServerProt = GameServerProt.CAM_LOOKAT_V3

    override fun encode(
        buffer: JagByteBuf,
        message: CamLookAtV3,
    ) {
        buffer.p2(message.height)
        buffer.p2Alt3(message.x)
        buffer.p1Alt1(message.rate2)
        buffer.p1(message.rate)
        buffer.p1Alt2(message.heightRelative.toInt())
        buffer.p2(message.z)
    }
}
