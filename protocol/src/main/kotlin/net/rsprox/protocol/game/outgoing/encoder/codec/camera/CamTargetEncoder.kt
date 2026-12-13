package net.rsprox.protocol.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamTarget

@Consistent
public class CamTargetEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CamTarget> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamTarget,
    ) {
        when (val target = message.type) {
            is CamTarget.PlayerCamTarget -> {
                buffer.p1(0)
                buffer.p2(target.index)
            }
            is CamTarget.NpcCamTarget -> {
                buffer.p1(1)
                buffer.p2(target.index)
            }
            is CamTarget.WorldEntityTarget -> {
                buffer.p1(2)
                buffer.p2(target.index)
            }
        }
    }
}
