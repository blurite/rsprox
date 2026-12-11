package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamMoveTo
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class CamMoveToEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, CamMoveTo> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamMoveTo,
    ) {
        buffer.p2Alt1(message.height)
        buffer.p1Alt1(message.speed)
        buffer.p1Alt1(message.accel)
        buffer.p1Alt3(message.localX)
        buffer.p1Alt1(message.localZ)
    }
}
