package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.player.writeOfferSlot
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.UpdateStockmarketSlotV2
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class UpdateStockmarketSlotV2Encoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, UpdateStockmarketSlotV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateStockmarketSlotV2,
    ) {
        buffer.writeOfferSlot(message, emptySlotHasOffer = true)
    }
}
