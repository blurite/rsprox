package net.rsprox.protocol.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamTargetV2

@Consistent
public class CamTargetV2Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CamTargetV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamTargetV2,
    ) {
        val (kind, world, target) =
            when (val type = message.type) {
                is CamTargetV2.PlayerCamTarget -> Triple(0, type.worldEntityIndex, type.targetIndex)
                is CamTargetV2.NpcCamTarget -> Triple(1, type.worldEntityIndex, type.targetIndex)
                is CamTargetV2.WorldEntityTarget -> Triple(2, type.worldEntityIndex, type.targetIndex)
            }
        buffer.p1(kind)
        buffer.p2(world?.takeUnless { it == -1 } ?: 0)
        buffer.p2(target ?: -1)
    }
}
