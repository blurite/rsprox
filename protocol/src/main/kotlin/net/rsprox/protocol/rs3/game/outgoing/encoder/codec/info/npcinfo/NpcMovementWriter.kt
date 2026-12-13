package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.info.npcinfo

import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.bitbuffer.BitBuf
import net.rsprot.buffer.bitbuffer.toBitBuf
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcUpdateType.MovementType
import net.rsprox.protocol.toInt

public fun JagByteBuf.writeNpcMovement(
    message: NpcInfo,
    writeAddition: (BitBuf, NpcUpdateType.Add, Boolean, Int) -> Unit,
) {
    require(message.coordinateBits in 1..31) { "NPC info requires the coordinate width from the current rebuild" }
    require(message.retained.size <= UByte.MAX_VALUE.toInt())
    require(message.additions.size < END_OF_ADDITIONS)
    val additionBits = 2 * message.coordinateBits + Short.SIZE_BITS * 2 + ADDITION_FLAGS_BITS
    val maxBits =
        Byte.SIZE_BITS + message.retained.size * MAX_RETAINED_BITS +
            message.additions.size * additionBits + Short.SIZE_BITS
    buffer.ensureWritable((maxBits + Byte.SIZE_BITS - 1) / Byte.SIZE_BITS)
    buffer.toBitBuf().use { bits ->
        bits.pBits(Byte.SIZE_BITS, message.retained.size)
        for ((movement, hasExtensions) in message.retained) {
            when (movement) {
                NpcUpdateType.Idle -> bits.pBits(1, 0)
                NpcUpdateType.Remove -> bits.pBits(3, 0b111)
                is NpcUpdateType.Active -> bits.writeMovement(movement, hasExtensions)
                is NpcUpdateType.Add -> error("NPC addition in a retained slot")
            }
        }
        for ((index, hasExtensions) in message.additions) {
            require(index in 0..<END_OF_ADDITIONS)
            val addition =
                message.updates[index] as? NpcUpdateType.Add ?: error("Missing NPC addition for index $index")
            bits.pBits(Short.SIZE_BITS, index)
            writeAddition(bits, addition, hasExtensions, message.coordinateBits)
        }
        if (message.terminatedAdditions) {
            bits.pBits(Short.SIZE_BITS, END_OF_ADDITIONS)
        }
    }
}

private fun BitBuf.writeMovement(
    movement: NpcUpdateType.Active,
    hasExtensions: Boolean,
) {
    pBits(1, 1)
    when (movement.movementType) {
        MovementType.EXT_ONLY -> {
            require(hasExtensions)
            pBits(2, 0)
            return
        }
        MovementType.WALK -> {
            pBits(2, 1)
            pBits(3, requireNotNull(movement.direction1))
        }
        MovementType.CRAWL, MovementType.RUN -> {
            pBits(2, 2)
            val run = movement.movementType == MovementType.RUN
            pBits(1, run.toInt())
            pBits(3, requireNotNull(movement.direction1))
            if (run) {
                pBits(3, requireNotNull(movement.direction2))
            }
        }
    }
    pBits(1, hasExtensions.toInt())
}

private const val END_OF_ADDITIONS = 0xFFFF
private const val ADDITION_FLAGS_BITS = 7
private const val MAX_RETAINED_BITS = 11
