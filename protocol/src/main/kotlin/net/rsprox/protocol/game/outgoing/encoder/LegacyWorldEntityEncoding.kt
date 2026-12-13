package net.rsprox.protocol.game.outgoing.encoder

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.common.CoordFine
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.EnabledOpsExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityCoordDelta
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoMessage
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityMovement.Command
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityUpdateType

/** Writes the historical world-entity layouts used before the obfuscated formats were introduced. */
public object LegacyWorldEntityEncoding {
    public fun write(
        buffer: JagByteBuf,
        message: WorldEntityInfoMessage,
        base: CoordGrid,
        version: Int,
        sequenceUpdates: Boolean = false,
    ) {
        require(version in 1..6)
        require(message.retained.size <= 25 && message.additionOrder.size <= 25)
        buffer.p1(message.retained.size)
        for ((_, command) in message.retained) {
            when (command) {
                Command.Remove -> buffer.p1(0)
                is Command.GridStep -> {
                    require(version <= 2)
                    buffer.p1(1)
                    buffer.p1(command.deltaX)
                    buffer.p1(command.deltaZ)
                    buffer.p2(command.angle)
                    buffer.p1(command.moveSpeed.id)
                }
                is Command.Idle -> {
                    require(version >= 3)
                    buffer.p1(1)
                    if (version == 6) buffer.writeExtendedInfo(command.extendedInfo, sequenceUpdates)
                }
                is Command.FineStep -> {
                    require(version >= 3)
                    require(command.opcode in 2..255)
                    buffer.p1(command.opcode)
                    buffer.writeDelta(command.delta)
                    if (version == 6) buffer.writeExtendedInfo(command.extendedInfo, sequenceUpdates)
                }
            }
        }
        for (index in message.additionOrder) {
            require(index in 0..<4096)
            buffer.p2(index)
            when (val addition = message.updates.getValue(index)) {
                is WorldEntityUpdateType.LowResolutionToHighResolutionV1 -> {
                    require(version <= 2)
                    buffer.writeSize(addition.sizeX, addition.sizeZ)
                    buffer.p1((addition.coordGrid.x - base.x) and 0x3FFF)
                    buffer.p1((addition.coordGrid.z - base.z) and 0x3FFF)
                    buffer.p2(addition.angle)
                    buffer.p2(addition.unknownProperty)
                }
                is WorldEntityUpdateType.LowResolutionToHighResolutionV2 -> {
                    require(version == 3 || version == 4)
                    buffer.writeSize(addition.sizeX, addition.sizeZ)
                    buffer.p1(addition.level)
                    buffer.writeAdditionDelta(addition.coordFine, base, addition.angle, addition.coordinateDelta)
                    if (version == 4) {
                        buffer.p2(requireNotNull(addition.centerFineOffsetX))
                        buffer.p2(requireNotNull(addition.centerFineOffsetZ))
                    }
                }
                is WorldEntityUpdateType.LowResolutionToHighResolutionV3 -> {
                    require(version == 5)
                    buffer.writeSize(addition.sizeX, addition.sizeZ)
                    buffer.p2(addition.id)
                    buffer.writeAdditionDelta(addition.coordFine, base, addition.angle, addition.coordinateDelta)
                    buffer.p1(addition.priority)
                }
                is WorldEntityUpdateType.LowResolutionToHighResolutionV4 -> {
                    require(version == 6)
                    buffer.writeSize(addition.sizeX, addition.sizeZ)
                    buffer.p2(addition.id)
                    buffer.writeAdditionDelta(addition.coordFine, base, addition.angle, addition.coordinateDelta)
                    buffer.p1(addition.priority)
                    buffer.writeExtendedInfo(addition.extendedInfo, sequenceUpdates)
                }
                else -> error("World entity $index has no addition")
            }
        }
    }

    private fun JagByteBuf.writeSize(
        sizeX: Int,
        sizeZ: Int,
    ) {
        require(sizeX in 0..2040 && sizeZ in 0..2040 && sizeX % 8 == 0 && sizeZ % 8 == 0)
        p1(sizeX / 8)
        p1(sizeZ / 8)
    }

    private fun JagByteBuf.writeAdditionDelta(
        coord: CoordFine,
        base: CoordGrid,
        angle: Int,
        recorded: WorldEntityCoordDelta?,
    ) {
        val x = coord.x - (base.x shl 7)
        val y = coord.y
        val z = coord.z - (base.z shl 7)
        val delta = recorded?.takeIf { it.x == x && it.y == y && it.z == z && it.angle == angle }
        val widths = width(x) or (width(y) shl 2) or (width(z) shl 4) or (width(angle) shl 6)
        writeDelta(delta ?: WorldEntityCoordDelta(widths, x, y, z, angle))
    }

    private fun JagByteBuf.writeDelta(delta: WorldEntityCoordDelta) {
        require(delta.widthCodes in 0..255)
        p1(delta.widthCodes)
        val components = intArrayOf(delta.x, delta.y, delta.z, delta.angle)
        for ((index, value) in components.withIndex()) {
            val widthCode = delta.widthCodes ushr (index * 2) and 3
            require(width(value) <= widthCode) { "World entity delta exceeds its component width" }
            when (widthCode) {
                1 -> p1(value)
                2 -> p2(value)
                3 -> p4(value)
            }
        }
    }

    private fun width(value: Int): Int =
        when (value) {
            0 -> 0
            in Byte.MIN_VALUE..Byte.MAX_VALUE -> 1
            in Short.MIN_VALUE..Short.MAX_VALUE -> 2
            else -> 3
        }

    private fun JagByteBuf.writeExtendedInfo(
        blocks: List<ExtendedInfo>,
        sequenceUpdates: Boolean,
    ) {
        val sequence = blocks.filterIsInstance<SequenceExtendedInfo>().singleOrNull()
        val ops = blocks.filterIsInstance<EnabledOpsExtendedInfo>().singleOrNull()
        val flags = (if (sequence == null) 0 else 1) or (if (ops == null) 0 else 2)
        require((sequence == null || sequenceUpdates) && Integer.bitCount(flags) == blocks.size)
        p1(flags)
        sequence?.let {
            p2(it.id)
            p1(it.delay)
        }
        ops?.let { p1(it.value) }
    }
}
