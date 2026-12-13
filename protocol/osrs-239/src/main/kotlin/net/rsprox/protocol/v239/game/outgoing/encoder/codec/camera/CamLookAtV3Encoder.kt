package net.rsprox.protocol.v239.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamLookAtV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v239.game.outgoing.decoder.prot.GameServerProt

internal class CamLookAtV3Encoder : MessageEncoder<GameServerProt, CamLookAtV3> {
    override val prot: GameServerProt = GameServerProt.CAM_LOOKAT_V3

    override fun encode(
        buffer: JagByteBuf,
        message: CamLookAtV3,
    ) {
        buffer.p1Alt3(message.heightRelative.toInt())
        buffer.p1Alt2(message.rate)
        buffer.p2(message.height)
        buffer.p2Alt3(message.z)
        buffer.p2(message.x)
        buffer.p1Alt3(message.rate2)
    }
}
