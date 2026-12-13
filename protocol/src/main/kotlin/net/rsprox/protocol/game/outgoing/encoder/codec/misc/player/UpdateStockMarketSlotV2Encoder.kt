package net.rsprox.protocol.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStockMarketSlotV2

@Consistent
public class UpdateStockMarketSlotV2Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateStockMarketSlotV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateStockMarketSlotV2,
    ) {
        buffer.p1(message.slot)
        val legacy = message.version < 2
        val directStatus = message.version == 1 && message.status != 0 && message.status and 7 != 7
        if (directStatus) {
            buffer.p1(message.status)
        } else {
            buffer.p1(7)
            buffer.p1(message.version)
            buffer.p1(message.status)
        }
        buffer.p2(message.obj)
        if (legacy) buffer.p4(message.price.toInt()) else buffer.p8(message.price)
        buffer.p4(message.count)
        buffer.p4(message.completedCount)
        if (legacy) {
            buffer.p4(message.completedGold.toInt())
            buffer.buffer.writeZero(if (directStatus) 14 else 12)
        } else {
            buffer.p8(message.completedGold)
            buffer.p4(message.extension.size)
            for (byte in message.extension) buffer.p1(byte)
        }
    }
}
