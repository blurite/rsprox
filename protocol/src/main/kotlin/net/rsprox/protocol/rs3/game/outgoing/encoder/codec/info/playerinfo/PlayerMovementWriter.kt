package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.info.playerinfo

import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.bitbuffer.BitBuf
import net.rsprot.buffer.bitbuffer.toBitBuf
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerMovement
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerMovement.External
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerMovement.Local
import net.rsprox.protocol.toInt

public fun JagByteBuf.writePlayerMovement(passes: List<List<PlayerMovement>>) {
    require(passes.size == PASS_COUNT) { "Player info requires $PASS_COUNT movement passes" }
    for (movements in passes) {
        val bitCount = movements.sumOf { movement -> 1 + movement.bitCount() }
        buffer.ensureWritable((bitCount + Byte.SIZE_BITS - 1) / Byte.SIZE_BITS)
        buffer.toBitBuf().use { bits ->
            for (movement in movements) {
                bits.pBits(1, (movement !is PlayerMovement.Skip).toInt())
                when (movement) {
                    is PlayerMovement.Skip -> bits.writeSkipCount(movement.following)
                    is PlayerMovement.HighResolution -> bits.writeLocalMovement(movement)
                    is External -> bits.writeExternalMovement(movement, 0)
                }
            }
        }
    }
}

private fun skipCountSelector(count: Int): Int {
    require(count in 0..MAX_SKIP_COUNT)
    return when (count) {
        0 -> 0
        in 1..MAX_SHORT_SKIP -> 1
        in (MAX_SHORT_SKIP + 1)..UByte.MAX_VALUE.toInt() -> 2
        else -> 3
    }
}

private fun BitBuf.writeSkipCount(count: Int) {
    val selector = skipCountSelector(count)
    pBits(2, selector)
    val width = SKIP_COUNT_WIDTHS[selector]
    if (width != 0) {
        pBits(width, count)
    }
}

private fun BitBuf.writeLocalMovement(movement: PlayerMovement.HighResolution) {
    val local = movement.update
    pBits(1, movement.hasExtensions.toInt())
    when (local) {
        is Local.IdleOrRemove -> {
            pBits(2, 0)
            // Only a removal carries the external-update flag.
            if (local.removed) {
                val transition = local.transition
                pBits(1, (transition != null).toInt())
                if (transition != null) {
                    writeExternalMovement(transition, 0)
                }
            }
        }
        is Local.Walk -> {
            pBits(2, 1)
            pBits(3, local.direction)
            val intermediate = local.intermediateDirection
            pBits(1, (intermediate != null).toInt())
            if (intermediate != null) {
                pBits(2, intermediate)
            }
        }
        is Local.Run -> {
            pBits(2, 2)
            pBits(4, local.direction)
        }
        is Local.Teleport -> {
            pBits(2, 3)
            pBits(1, local.large.toInt())
            pBits(3, local.mode)
            pBits(2, local.levelDelta)
            val width = if (local.large) LARGE_TELEPORT_DELTA_BITS else SMALL_TELEPORT_DELTA_BITS
            pBits(width, local.xDelta)
            pBits(width, local.zDelta)
        }
    }
}

private fun BitBuf.writeExternalMovement(
    movement: External,
    depth: Int,
) {
    require(depth < MAX_EXTERNAL_DEPTH)
    when (movement) {
        is External.Add -> {
            pBits(2, 0)
            val preceding = movement.preceding
            pBits(1, (preceding != null).toInt())
            if (preceding != null) {
                writeExternalMovement(preceding, depth + 1)
            }
            pBits(6, movement.x)
            pBits(6, movement.z)
            pBits(1, movement.hasExtensions.toInt())
        }
        is External.ChangeLevel -> {
            pBits(2, 1)
            pBits(2, movement.delta)
        }
        is External.StepRegion -> {
            pBits(2, 2)
            pBits(2, movement.levelDelta)
            pBits(3, movement.direction)
        }
        is External.MoveRegion -> {
            pBits(2, 3)
            pBits(2, movement.movementMode)
            pBits(2, movement.levelDelta)
            pBits(8, movement.xDelta)
            pBits(8, movement.zDelta)
        }
    }
}

private fun PlayerMovement.bitCount(): Int {
    return when (this) {
        is PlayerMovement.Skip -> 2 + SKIP_COUNT_WIDTHS[skipCountSelector(following)]
        is PlayerMovement.HighResolution -> 3 + update.bitCount()
        is External -> externalBitCount(0)
    }
}

private fun Local.bitCount(): Int {
    return when (this) {
        is Local.IdleOrRemove -> if (removed) 1 + (transition?.externalBitCount(0) ?: 0) else 0
        is Local.Walk -> if (intermediateDirection == null) 4 else 6
        is Local.Run -> 4
        is Local.Teleport -> 6 + 2 * if (large) LARGE_TELEPORT_DELTA_BITS else SMALL_TELEPORT_DELTA_BITS
    }
}

private fun External.externalBitCount(depth: Int): Int {
    require(depth < MAX_EXTERNAL_DEPTH)
    return when (this) {
        is External.Add -> 16 + (preceding?.externalBitCount(depth + 1) ?: 0)
        is External.ChangeLevel -> 4
        is External.StepRegion -> 7
        is External.MoveRegion -> 22
    }
}

private const val PASS_COUNT = 4
private const val MAX_SKIP_COUNT = 2047
private const val MAX_SHORT_SKIP = 31
private const val LARGE_TELEPORT_DELTA_BITS = 14
private const val SMALL_TELEPORT_DELTA_BITS = 5
private const val MAX_EXTERNAL_DEPTH = 32
private val SKIP_COUNT_WIDTHS = intArrayOf(0, 5, 8, 11)
