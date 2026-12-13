package net.rsprox.protocol.v241.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamSkybox
import net.rsprox.protocol.v241.game.outgoing.decoder.prot.GameServerProt

internal class CamSkyboxEncoder : MessageEncoder<GameServerProt, CamSkybox> {
    override val prot: GameServerProt = GameServerProt.CAM_SKYBOX

    override fun encode(
        buffer: JagByteBuf,
        message: CamSkybox,
    ) {
        buffer.p4Alt1(message.model)
    }
}
