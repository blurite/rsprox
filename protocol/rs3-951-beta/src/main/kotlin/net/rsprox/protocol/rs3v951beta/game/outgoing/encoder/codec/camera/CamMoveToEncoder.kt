package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamMoveTo
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class CamMoveToEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, CamMoveTo> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamMoveTo,
    ) {
        buffer.p1Alt1(message.accel)
        buffer.p2Alt3(message.height)
        buffer.p1(message.localX)
        buffer.p1Alt2(message.localZ)
        buffer.p1Alt3(message.speed)
    }
}
