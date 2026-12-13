package net.rsprox.protocol.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStockMarketSlot

@Consistent
public class UpdateStockMarketSlotEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateStockMarketSlot> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateStockMarketSlot,
    ) {
        buffer.p1(message.slot)
        when (val update = message.update) {
            UpdateStockMarketSlot.ResetStockMarketSlot -> {
                buffer.p1(0)
                buffer.buffer.writeZero(18)
            }
            is UpdateStockMarketSlot.SetStockMarketSlot -> {
                buffer.p1(update.status)
                buffer.p2(update.obj)
                buffer.p4(update.price)
                buffer.p4(update.count)
                buffer.p4(update.completedCount)
                buffer.p4(update.completedGold)
            }
        }
    }
}
