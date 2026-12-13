package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.HintTrail

@Consistent
public class HintTrailEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, HintTrail> {
    override fun encode(
        buffer: JagByteBuf,
        message: HintTrail,
    ) {
        buffer.p1(message.slot)
        buffer.pSmart2or4null(message.modelId)
        val trail = message.trail
        if (message.modelId == -1) {
            require(trail == null) { "A cleared hint trail cannot contain points" }
        } else {
            requireNotNull(trail)
            require(trail.points.size == trail.count.coerceAtLeast(0)) { "Incorrect hint-trail point count" }
            buffer.pSmart1or2s(trail.count)
            buffer.p2(trail.baseX)
            buffer.p2(trail.baseZ)
            for (point in trail.points) {
                buffer.p1(point.deltaX)
                buffer.p1(point.deltaZ)
            }
        }
    }
}
