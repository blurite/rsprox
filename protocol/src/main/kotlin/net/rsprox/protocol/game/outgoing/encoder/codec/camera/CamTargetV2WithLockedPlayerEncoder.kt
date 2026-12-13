package net.rsprox.protocol.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamTargetV2

@Consistent
public class CamTargetV2WithLockedPlayerEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CamTargetV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamTargetV2,
    ) {
        when (val target = message.type) {
            is CamTargetV2.PlayerCamTarget -> {
                buffer.p1(0)
                buffer.p2(target.targetIndex)
                buffer.p2(0)
            }
            is CamTargetV2.NpcCamTarget -> {
                buffer.p1(1)
                buffer.p2(target.targetIndex)
                buffer.p2(0)
            }
            is CamTargetV2.WorldEntityTarget -> {
                buffer.p1(2)
                buffer.p2(target.worldEntityIndex)
                buffer.p2(requireNotNull(target.cameraLockedPlayerIndex))
            }
        }
    }
}
