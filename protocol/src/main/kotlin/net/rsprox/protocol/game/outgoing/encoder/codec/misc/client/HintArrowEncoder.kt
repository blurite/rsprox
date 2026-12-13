package net.rsprox.protocol.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.HintArrow

@Consistent
public class HintArrowEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, HintArrow> {
    override fun encode(
        buffer: JagByteBuf,
        message: HintArrow,
    ) {
        when (val type = message.type) {
            HintArrow.ResetHintArrow -> {
                buffer.p1(0)
                buffer.p4(0)
                buffer.p1(0)
            }
            is HintArrow.NpcHintArrow -> {
                buffer.p1(1)
                buffer.p2(type.index)
                buffer.p3(0)
            }
            is HintArrow.PlayerHintArrow -> {
                buffer.p1(10)
                buffer.p2(type.index)
                buffer.p3(0)
            }
            is HintArrow.WorldEntityHintArrow -> {
                buffer.p1(11)
                buffer.p2(type.index)
                buffer.p3(type.height)
            }
            is HintArrow.TileHintArrow -> {
                buffer.p1(type.positionId)
                buffer.p2(type.x)
                buffer.p2(type.z)
                buffer.p1(type.height)
            }
        }
    }
}
