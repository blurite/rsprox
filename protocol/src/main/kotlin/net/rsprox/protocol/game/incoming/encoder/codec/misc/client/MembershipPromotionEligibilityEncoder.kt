package net.rsprox.protocol.game.incoming.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.client.MembershipPromotionEligibility

@Consistent
public class MembershipPromotionEligibilityEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, MembershipPromotionEligibility> {
    override fun encode(
        buffer: JagByteBuf,
        message: MembershipPromotionEligibility,
    ) {
        buffer.p1(message.eligibleForIntroductoryPrice)
        buffer.p1(message.eligibleForTrialPurchase)
    }
}
