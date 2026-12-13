package net.rsprox.protocol.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateTradingPost

@Consistent
public class UpdateTradingPostEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateTradingPost> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateTradingPost,
    ) {
        when (val update = message.updateType) {
            UpdateTradingPost.ResetTradingPost -> buffer.p1(0)
            is UpdateTradingPost.SetTradingPostOfferList -> {
                buffer.writeTradingPostHeader(update.age, update.obj, update.status, update.offers.size)
                for (offer in update.offers) {
                    buffer.writeTradingPostOffer(offer.name, offer.previousName, offer.world, offer.time)
                    buffer.p4(offer.price)
                    buffer.p4(offer.count)
                }
            }
        }
    }
}
