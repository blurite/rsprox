package net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.UpdateStockmarketSlotV2
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class UpdateStockmarketSlotV2Decoder : ProxyMessageDecoder<UpdateStockmarketSlotV2> {
    override val prot: ClientProt = GameServerProt.UPDATE_STOCKMARKET_SLOT_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateStockmarketSlotV2 {
        val group = buffer.g1()
        val slot = buffer.g1()
        require(slot < SLOT_COUNT) { "Invalid stock-market slot $slot" }
        val state = buffer.g1()
        if (state == EMPTY_STATE) {
            val reserved = List(EMPTY_SLOT_RESERVED_LENGTH) { buffer.g1() }
            return UpdateStockmarketSlotV2(group, slot, state, null, reserved)
        }
        val version = if (state and STATE_MASK == VERSIONED_STATE) buffer.g1() else null
        val offer = readOffer(buffer, version)
        val reservedCount =
            when {
                version == null -> UNVERSIONED_RESERVED_LENGTH
                version < WIDE_PRICE_VERSION -> EARLY_VERSION_RESERVED_LENGTH
                version == FIRST_EXTENSION_VERSION -> FIRST_EXTENSION_CAPACITY - requireNotNull(offer.extensionLength)
                else -> 0
            }
        val reserved = List(reservedCount) { buffer.g1() }
        return UpdateStockmarketSlotV2(group, slot, state, offer, reserved)
    }

    private fun readOffer(
        buffer: JagByteBuf,
        version: Int?,
    ): UpdateStockmarketSlotV2.Offer {
        val updatedState = if (version != null) buffer.g1() else null
        val objectId = if (version != null && version >= WIDE_OBJECT_ID_VERSION) buffer.g3() else buffer.g2()
        val wide = version != null && version >= WIDE_PRICE_VERSION
        val price = if (wide) buffer.g8() else buffer.g4().toUInt().toLong()
        val quantity = buffer.g4()
        val completedQuantity = buffer.g4()
        val total = if (wide) buffer.g8() else buffer.g4().toUInt().toLong()
        val extensionLength = if (wide) buffer.g4() else null
        val extensionCapacity = if (version == FIRST_EXTENSION_VERSION) FIRST_EXTENSION_CAPACITY else 0
        if (extensionLength != null) {
            require(extensionLength in 0..extensionCapacity) { "Offer extension exceeds its fixed envelope" }
        }
        val extension = List(extensionLength ?: 0) { buffer.g1() }
        return UpdateStockmarketSlotV2.Offer(
            version = version,
            updatedState = updatedState,
            objectId = objectId,
            price = price,
            quantity = quantity,
            completedQuantity = completedQuantity,
            total = total,
            extensionLength = extensionLength,
            extension = extension,
        )
    }

    private companion object {
        const val SLOT_COUNT = 8
        const val STATE_MASK = 0x7
        const val VERSIONED_STATE = 0x7
        const val WIDE_PRICE_VERSION = 2
        const val WIDE_OBJECT_ID_VERSION = 3
        const val FIRST_EXTENSION_VERSION = 2
        const val FIRST_EXTENSION_CAPACITY = 1
        const val UNVERSIONED_RESERVED_LENGTH = 15
        const val EARLY_VERSION_RESERVED_LENGTH = 13
        const val EMPTY_STATE = 0
        const val EMPTY_SLOT_RESERVED_LENGTH = 33
    }
}
