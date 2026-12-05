package net.rsprox.proxy.replay

import io.netty.buffer.Unpooled
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvFull
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvPartial

internal class ReplaySeekInventories(
    private val output: MutableList<ReplayFrame?>,
) {
    private val pending = mutableMapOf<Target, Updates>()

    fun full(
        index: Int,
        update: UpdateInvFull,
    ) {
        val updates = updatesFor(Target(update.combinedId, update.inventoryId))
        updates.fullIndex?.let { output[it] = null }
        updates.partialIndices.forEach { output[it] = null }
        updates.partialIndices.clear()
        updates.slots.clear()
        updates.fullIndex = index
    }

    fun partial(
        index: Int,
        update: UpdateInvPartial,
    ) {
        val updates = updatesFor(Target(update.combinedId, update.inventoryId))
        updates.partialIndices.add(index)
        for (obj in update.objs) updates.slots[obj.slot] = obj
    }

    fun flush() {
        for ((target, updates) in pending) mergePartials(target, updates)
        pending.clear()
    }

    private fun updatesFor(target: Target): Updates {
        pending[target]?.let { return it }
        val iterator = pending.iterator()
        for ((other, updates) in iterator) {
            if (!target.aliases(other)) continue
            mergePartials(other, updates)
            iterator.remove()
        }
        return Updates().also { pending[target] = it }
    }

    private fun mergePartials(
        target: Target,
        updates: Updates,
    ) {
        if (updates.partialIndices.size < 2) return
        val lastIndex = updates.partialIndices.last()
        val last = checkNotNull(output[lastIndex])
        val maxPayloadSize = MAX_REPLAY_PACKET_GROUP_BYTES - (last.replayWireSize() - last.payload.size)
        val payload = encodePartial(target, updates.slots.values, maxPayloadSize) ?: return
        for (index in updates.partialIndices) output[index] = null
        output[lastIndex] = last.copy(payload = payload)
    }

    private fun encodePartial(
        target: Target,
        slots: Collection<UpdateInvPartial.IndexedObj>,
        maxPayloadSize: Int,
    ): ByteArray? {
        // All supported revisions share the partial update format. Full snapshots use revision-specific layouts.
        val payload = Unpooled.buffer()
        try {
            val buffer = payload.toJagByteBuf()
            buffer.p4(target.component.combinedId)
            buffer.p2(target.inventoryId)
            for (obj in slots) {
                buffer.pSmart1or2(obj.slot)
                buffer.p2(obj.id + 1)
                if (obj.id == -1) continue
                if (obj.count in 0..<255) {
                    buffer.p1(obj.count)
                } else {
                    buffer.p1(255)
                    buffer.p4(obj.count)
                }
            }
            if (payload.readableBytes() > maxPayloadSize) return null
            return ByteArray(payload.readableBytes()).also { payload.readBytes(it) }
        } finally {
            payload.release()
        }
    }

    private data class Target(
        val component: CombinedId,
        val inventoryId: Int,
    ) {
        private val clientInventoryId = if (component.combinedId < -70000) inventoryId + 32768 else inventoryId

        fun aliases(other: Target): Boolean {
            return clientInventoryId == other.clientInventoryId ||
                (component.combinedId >= 0 && component == other.component)
        }
    }

    private class Updates {
        var fullIndex: Int? = null
        val partialIndices = mutableListOf<Int>()
        val slots = mutableMapOf<Int, UpdateInvPartial.IndexedObj>()
    }
}
