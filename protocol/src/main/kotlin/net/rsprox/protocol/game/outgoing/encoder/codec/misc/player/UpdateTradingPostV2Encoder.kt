package net.rsprox.protocol.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateTradingPostV2

@Consistent
public class UpdateTradingPostV2Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateTradingPostV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateTradingPostV2,
    ) {
        val update = message.update
        if (update == null) {
            buffer.p1(0)
        } else {
            buffer.writeTradingPostHeader(update.age, update.obj, update.status, update.offers.size)
            for (offer in update.offers) {
                buffer.writeTradingPostOffer(offer.name, offer.previousName, offer.world, offer.time)
                buffer.p8(offer.price)
                buffer.p4(offer.count)
            }
        }
    }
}
