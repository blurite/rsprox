package net.rsprox.protocol.v240.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamLookAtV2
import net.rsprox.protocol.v240.game.outgoing.decoder.prot.GameServerProt

internal class CamLookAtV2Encoder : MessageEncoder<GameServerProt, CamLookAtV2> {
    override val prot: GameServerProt = GameServerProt.CAM_LOOKAT_V2

    override fun encode(
        buffer: JagByteBuf,
        message: CamLookAtV2,
    ) {
        buffer.p1Alt3(message.rate2)
        buffer.p2(message.height)
        buffer.p2(message.z)
        buffer.p1Alt3(message.rate)
        buffer.p2Alt1(message.x)
    }
}
