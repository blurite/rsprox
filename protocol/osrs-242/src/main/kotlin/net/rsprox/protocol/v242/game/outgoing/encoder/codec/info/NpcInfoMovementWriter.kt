package net.rsprox.protocol.v242.game.outgoing.encoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.bitbuffer.BitBuf
import net.rsprot.buffer.bitbuffer.toBitBuf
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfoMovement
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfoMovement.Movement

internal fun JagByteBuf.writeNpcMovement(
    movement: NpcInfoMovement,
    large: Boolean,
): List<Int> =
    buildList {
        // Each retained NPC needs at most 11 bits. A full addition needs at most 98 bits.
        buffer.ensureWritable((8 + movement.retained.size * 11 + movement.additions.size * 98 + 16 + 7) / 8)
        buffer.toBitBuf().use { bits ->
            bits.writeUnsigned(8, movement.retained.size)
            for ((index, step) in movement.retained) {
                if (bits.writeNpcStep(step)) add(index)
            }
            for (addition in movement.additions) {
                bits.writeAddition(addition, large)
                if (addition.hasExtendedInfo) add(addition.index)
            }
            if (movement.hasTerminator) bits.pBits(16, 0xFFFF)
        }
    }

private fun BitBuf.writeNpcStep(movement: Movement): Boolean {
    if (movement == Movement.Idle) {
        pBits(1, 0)
        return false
    }
    pBits(1, 1)
    return when (movement) {
        Movement.ExtendedInfo -> {
            pBits(2, 0)
            true
        }
        is Movement.Walk -> {
            pBits(2, 1)
            writeUnsigned(3, movement.direction)
            writeBit(movement.hasExtendedInfo)
            movement.hasExtendedInfo
        }
        is Movement.Crawl -> {
            pBits(2, 2)
            pBits(1, 0)
            writeUnsigned(3, movement.direction)
            writeBit(movement.hasExtendedInfo)
            movement.hasExtendedInfo
        }
        is Movement.Run -> {
            pBits(2, 2)
            pBits(1, 1)
            writeUnsigned(3, movement.firstDirection)
            writeUnsigned(3, movement.secondDirection)
            writeBit(movement.hasExtendedInfo)
            movement.hasExtendedInfo
        }
        Movement.Remove -> {
            pBits(2, 3)
            false
        }
        Movement.Idle -> error("Idle NPC movement was already written")
    }
}

private fun BitBuf.writeAddition(
    addition: NpcInfoMovement.Addition,
    large: Boolean,
) {
    require(addition.index != 0xFFFF) { "The NPC terminator is not a valid addition index" }
    writeUnsigned(16, addition.index)
    val deltaWidth = if (large) 8 else 6
    writeSigned(deltaWidth, addition.deltaX)
    val angleIndex = npcTurnAngles.indexOf(addition.angle)
    require(angleIndex >= 0) { "Invalid NPC spawn angle ${addition.angle}" }
    pBits(3, angleIndex)
    writeBit(addition.hasExtendedInfo)
    pBits(2, addition.typeIdSize.ordinal)
    writeUnsigned(addition.typeIdSize.bits, addition.id)

    val spawnCycle = addition.spawnCycle
    writeBit(spawnCycle != null)
    val cycleSize = addition.spawnCycleSize
    require((spawnCycle == null) == (cycleSize == null)) { "NPC spawn cycle and bit width must be provided together" }
    if (spawnCycle != null && cycleSize != null) {
        pBits(2, cycleSize.ordinal)
        if (cycleSize.bits == 32) pBits(32, spawnCycle) else writeUnsigned(cycleSize.bits, spawnCycle)
    }
    writeBit(addition.jump)
    writeSigned(deltaWidth, addition.deltaZ)
}

private val npcTurnAngles = intArrayOf(768, 1024, 1280, 512, 1536, 256, 0, 1792)
