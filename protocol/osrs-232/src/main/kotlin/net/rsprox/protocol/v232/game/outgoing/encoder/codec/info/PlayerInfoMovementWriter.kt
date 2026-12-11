package net.rsprox.protocol.v232.game.outgoing.encoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.bitbuffer.BitBuf
import net.rsprot.buffer.bitbuffer.toBitBuf
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoMovementV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoMovementV2.HighResolutionMovement
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoMovementV2.LowResolutionMovement

internal fun JagByteBuf.writePlayerMovement(movement: PlayerInfoMovementV2): List<Int> =
    buildList {
        writeHighPass(movement.activeHighResolution, this)
        writeHighPass(movement.inactiveHighResolution, this)
        writeLowPass(movement.inactiveLowResolution, this)
        writeLowPass(movement.activeLowResolution, this)
    }

private fun JagByteBuf.writeHighPass(
    entries: List<PlayerInfoMovementV2.HighResolutionEntry>,
    extended: MutableList<Int>,
) {
    buffer.ensureWritable((entries.sumOf { it.bitCount() } + 7) / 8)
    buffer.toBitBuf().use { bits ->
        for (entry in entries) {
            when (entry) {
                is PlayerInfoMovementV2.Skip -> bits.writeSkip(entry)
                is PlayerInfoMovementV2.HighResolutionUpdate -> bits.writeHighUpdate(entry, extended)
            }
        }
    }
}

private fun JagByteBuf.writeLowPass(
    entries: List<PlayerInfoMovementV2.LowResolutionEntry>,
    extended: MutableList<Int>,
) {
    buffer.ensureWritable((entries.sumOf { it.bitCount() } + 7) / 8)
    buffer.toBitBuf().use { bits ->
        for (entry in entries) {
            when (entry) {
                is PlayerInfoMovementV2.Skip -> bits.writeSkip(entry)
                is PlayerInfoMovementV2.LowResolutionUpdate -> {
                    bits.pBits(1, 1)
                    bits.writeLowUpdate(entry.index, entry.movement, extended)
                }
            }
        }
    }
}

private fun BitBuf.writeHighUpdate(
    update: PlayerInfoMovementV2.HighResolutionUpdate,
    extended: MutableList<Int>,
) {
    pBits(1, 1)
    writeBit(update.hasExtendedInfo)
    if (update.hasExtendedInfo) extended.add(update.index)
    when (val movement = update.movement) {
        HighResolutionMovement.Stationary -> {
            require(update.hasExtendedInfo) { "A stationary player command requires extended info" }
            pBits(2, 0)
        }
        is HighResolutionMovement.Remove -> {
            require(!update.hasExtendedInfo) { "A removed player cannot have high-resolution extended info" }
            pBits(2, 0)
            val region = movement.regionUpdate
            writeBit(region != null)
            if (region != null) writeLowUpdate(update.index, region, extended)
        }
        is HighResolutionMovement.Walk -> {
            pBits(2, 1)
            writeUnsigned(3, movement.direction)
        }
        is HighResolutionMovement.Run -> {
            pBits(2, 2)
            writeUnsigned(4, movement.direction)
        }
        is HighResolutionMovement.LocalTeleport -> {
            pBits(2, 3)
            pBits(1, 0)
            writeUnsigned(2, movement.levelDelta)
            writeSigned(5, movement.deltaX)
            writeSigned(5, movement.deltaZ)
        }
        is HighResolutionMovement.GlobalTeleport -> {
            pBits(2, 3)
            pBits(1, 1)
            writeUnsigned(2, movement.levelDelta)
            writeUnsigned(14, movement.deltaX)
            writeUnsigned(14, movement.deltaZ)
        }
    }
}

private fun BitBuf.writeLowUpdate(
    index: Int,
    movement: LowResolutionMovement,
    extended: MutableList<Int>,
) {
    when (movement) {
        is LowResolutionMovement.Add -> {
            pBits(2, 0)
            val prior = movement.priorRegionUpdate
            writeBit(prior != null)
            if (prior != null) writeLowUpdate(index, prior, extended)
            writeUnsigned(13, movement.x)
            writeUnsigned(13, movement.z)
            writeBit(movement.hasExtendedInfo)
            if (movement.hasExtendedInfo) extended.add(index)
        }
        is LowResolutionMovement.LevelChange -> {
            pBits(2, 1)
            writeUnsigned(2, movement.levelDelta)
        }
        is LowResolutionMovement.AdjacentRegion -> {
            pBits(2, 2)
            writeUnsigned(2, movement.levelDelta)
            writeUnsigned(3, movement.direction)
        }
        is LowResolutionMovement.RegionChange -> {
            pBits(2, 3)
            writeUnsigned(2, movement.levelDelta)
            writeUnsigned(8, movement.deltaX)
            writeUnsigned(8, movement.deltaZ)
        }
    }
}

private fun BitBuf.writeSkip(skip: PlayerInfoMovementV2.Skip) {
    val width = skip.size.bits
    require(skip.count >= 0 && skip.count ushr width == 0) { "Player skip does not fit its selected width" }
    pBits(1, 0)
    pBits(2, skip.size.ordinal)
    if (width > 0) pBits(width, skip.count)
}

private fun PlayerInfoMovementV2.HighResolutionEntry.bitCount(): Int =
    when (this) {
        is PlayerInfoMovementV2.Skip -> 3 + size.bits
        is PlayerInfoMovementV2.HighResolutionUpdate ->
            4 +
                when (val type = movement) {
                    HighResolutionMovement.Stationary -> 0
                    is HighResolutionMovement.Remove -> 1 + (type.regionUpdate?.bitCount() ?: 0)
                    is HighResolutionMovement.Walk -> 3
                    is HighResolutionMovement.Run -> 4
                    is HighResolutionMovement.LocalTeleport -> 13
                    is HighResolutionMovement.GlobalTeleport -> 31
                }
    }

private fun PlayerInfoMovementV2.LowResolutionEntry.bitCount(): Int =
    when (this) {
        is PlayerInfoMovementV2.Skip -> 3 + size.bits
        is PlayerInfoMovementV2.LowResolutionUpdate -> 1 + movement.bitCount()
    }

private fun LowResolutionMovement.bitCount(): Int =
    when (this) {
        is LowResolutionMovement.Add -> 30 + (priorRegionUpdate?.bitCount() ?: 0)
        is LowResolutionMovement.LevelChange -> 4
        is LowResolutionMovement.AdjacentRegion -> 7
        is LowResolutionMovement.RegionChange -> 20
    }

internal fun BitBuf.writeBit(value: Boolean) {
    pBits(1, if (value) 1 else 0)
}

internal fun BitBuf.writeUnsigned(
    bits: Int,
    value: Int,
) {
    require(value >= 0 && value ushr bits == 0) { "$value does not fit in $bits unsigned bits" }
    pBits(bits, value)
}

internal fun BitBuf.writeSigned(
    bits: Int,
    value: Int,
) {
    val bound = 1 shl (bits - 1)
    require(value in -bound..<bound) { "$value does not fit in $bits signed bits" }
    pBits(bits, value and ((1 shl bits) - 1))
}
