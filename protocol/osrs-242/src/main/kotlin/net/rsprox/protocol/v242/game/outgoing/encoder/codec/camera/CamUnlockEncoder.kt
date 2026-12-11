package net.rsprox.protocol.v242.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamUnlock
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt

internal class CamUnlockEncoder : MessageEncoder<GameServerProt, CamUnlock> {
    override val prot: GameServerProt = GameServerProt.CAM_UNLOCK

    override fun encode(
        buffer: JagByteBuf,
        message: CamUnlock,
    ) {
        buffer.p1Alt1(message.unlock.toInt())
    }
}
