package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamLookAt
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class CamLookAtEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, CamLookAt> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamLookAt,
    ) {
        buffer.p2Alt2(message.height)
        buffer.p1Alt2(message.localX)
        buffer.p1Alt1(message.accel)
        buffer.p1Alt2(message.speed)
        buffer.p1Alt1(message.localZ)
    }
}
