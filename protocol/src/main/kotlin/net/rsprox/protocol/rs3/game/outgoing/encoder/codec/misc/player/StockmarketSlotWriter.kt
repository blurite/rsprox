package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.UpdateStockmarketSlotV2

private const val SLOT_COUNT = 8
private const val STATE_MASK = 7
private const val VERSIONED_STATE = 7
private const val WIDE_PRICE_VERSION = 2
private const val WIDE_OBJECT_ID_VERSION = 3

public fun JagByteBuf.writeOfferSlot(
    message: UpdateStockmarketSlotV2,
    emptySlotHasOffer: Boolean,
) {
    require(message.slot in 0..<SLOT_COUNT) { "Invalid stock-market slot" }
    p1(message.group)
    p1(message.slot)
    p1(message.state)
    val offer = message.offer
    if (!emptySlotHasOffer && message.state == 0) {
        require(offer == null && message.reserved.size == 33) { "Invalid empty stock-market slot" }
        writeReservedBytes(message.reserved, offset = 0, length = 33)
        return
    }

    requireNotNull(offer)
    val version = offer.version
    require(
        (message.state and STATE_MASK == VERSIONED_STATE) == (version != null),
    ) { "Offer version does not match state" }
    if (version != null) {
        p1(version)
    }
    if (emptySlotHasOffer || version != null) {
        p1(requireNotNull(offer.updatedState))
    }
    if (version != null && version >= WIDE_OBJECT_ID_VERSION) {
        p3(offer.objectId)
    } else {
        p2(offer.objectId)
    }
    val wide = version != null && version >= WIDE_PRICE_VERSION
    writeOfferAmount(offer.price, wide)
    p4(offer.quantity)
    p4(offer.completedQuantity)
    writeOfferAmount(offer.total, wide)
    if (wide) {
        val extensionLength = requireNotNull(offer.extensionLength)
        val capacity = if (version == WIDE_PRICE_VERSION) 1 else 0
        require(extensionLength in 0..capacity && extensionLength == offer.extension.size) {
            "Invalid stock-market extension length"
        }
        p4(extensionLength)
        writeReservedBytes(offer.extension, offset = 0, length = extensionLength)
    }
    val reservedLength =
        when {
            version == null -> if (emptySlotHasOffer) 14 else 15
            version < WIDE_PRICE_VERSION -> 13
            version == WIDE_PRICE_VERSION -> 1 - requireNotNull(offer.extensionLength)
            else -> 0
        }
    require(message.reserved.size == reservedLength) { "Incorrect reserved stock-market payload size" }
    writeReservedBytes(message.reserved, offset = 0, length = reservedLength)
}

private fun JagByteBuf.writeOfferAmount(
    amount: Long,
    wide: Boolean,
) {
    if (wide) {
        p8(amount)
    } else {
        require(amount in 0..UInt.MAX_VALUE.toLong()) { "Offer amount does not fit an unsigned int" }
        p4(amount.toInt())
    }
}
