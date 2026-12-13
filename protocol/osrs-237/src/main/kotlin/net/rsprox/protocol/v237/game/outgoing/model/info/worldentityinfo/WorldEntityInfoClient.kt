package net.rsprox.protocol.v237.game.outgoing.model.info.worldentityinfo

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.common.CoordFine
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.EnabledOpsExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityCoordDelta
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfo
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoDecoder
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoMessage
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV2
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV3
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV4
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV5
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV6
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV7
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityMoveSpeed
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityMovement
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityUpdateType

public class WorldEntityInfoClient : WorldEntityInfoDecoder {
    private var transmittedWorldEntityCount: Int = 0
    private val transmittedWorldEntity: IntArray = IntArray(25)
    private val worldEntity: Array<Any?> = arrayOfNulls(4096)
    private val earlyRemovals: MutableSet<Int> = mutableSetOf()
    private val updates: MutableMap<Int, WorldEntityUpdateType> = mutableMapOf()

    override fun decode(
        buffer: JagByteBuf,
        baseCoord: CoordGrid,
        version: Int,
    ): WorldEntityInfoMessage {
        updates.clear()
        earlyRemovals.clear()
        val retained = mutableListOf<WorldEntityMovement>()
        val additionOrder: List<Int>
        if (version >= 7) {
            decodeHighResolutionV5(buffer, retained)
            additionOrder = decodeAdditions { decodeLowResolutionV5(buffer, baseCoord) }
        } else if (version >= 6) {
            decodeHighResolutionV4(buffer, retained)
            additionOrder = decodeAdditions { decodeLowResolutionV4(buffer, baseCoord) }
        } else if (version >= 5) {
            decodeHighResolutionV3(buffer, retained)
            additionOrder = decodeAdditions { decodeLowResolutionV3(buffer, baseCoord) }
        } else if (version >= 3) {
            decodeHighResolutionV2(buffer, retained)
            additionOrder = decodeAdditions { decodeLowResolutionV2(buffer, baseCoord, version) }
        } else {
            decodeHighResolutionV1(buffer, retained)
            additionOrder = decodeAdditions { decodeLowResolutionV1(buffer, baseCoord) }
        }
        val updates = updates.toMap()
        return when (version) {
            1 -> WorldEntityInfo(updates, additionOrder, retained)
            2 -> WorldEntityInfoV2(updates, additionOrder, retained)
            3 -> WorldEntityInfoV3(updates, additionOrder, retained)
            4 -> WorldEntityInfoV4(updates, additionOrder, retained)
            5 -> WorldEntityInfoV5(earlyRemovals.toSet(), updates, additionOrder, retained)
            6 -> WorldEntityInfoV6(earlyRemovals.toSet(), updates, additionOrder, retained)
            7 -> WorldEntityInfoV7(earlyRemovals.toSet(), updates, additionOrder, retained)
            else -> error("Invalid version: $version")
        }
    }

    private inline fun decodeAdditions(decode: () -> Unit): List<Int> {
        val additionStart = transmittedWorldEntityCount
        decode()
        return (additionStart..<transmittedWorldEntityCount).map { transmittedWorldEntity[it] }
    }

    private fun decodeHighResolutionV1(
        buffer: JagByteBuf,
        retained: MutableList<WorldEntityMovement>,
    ) {
        val count = buffer.g1()
        if (count < transmittedWorldEntityCount) {
            throw RuntimeException("dang")
        }
        if (count > transmittedWorldEntityCount) {
            throw RuntimeException("dang!")
        }
        this.transmittedWorldEntityCount = 0
        for (i in 0..<count) {
            val index = this.transmittedWorldEntity[i]
            val worldEntity = checkNotNull(this.worldEntity[index]) as WorldEntityV1
            val keep = buffer.g1() == 1
            if (!keep) {
                this.worldEntity[index] = null
                updates[index] = WorldEntityUpdateType.HighResolutionToLowResolution
                retained += WorldEntityMovement(index, WorldEntityMovement.Command.Remove)
                continue
            }
            this.transmittedWorldEntity[this.transmittedWorldEntityCount++] = index
            val dx = buffer.g1()
            val dz = buffer.g1()
            val angle = buffer.g2()
            val moveSpeed = buffer.g1()
            val coord = worldEntity.coordGrid
            worldEntity.coordGrid = CoordGrid(coord.level, coord.x + dx, coord.z + dz)
            worldEntity.angle = angle
            worldEntity.moveSpeed = WorldEntityMoveSpeed.Companion[moveSpeed]
            retained +=
                WorldEntityMovement(index, WorldEntityMovement.Command.GridStep(dx, dz, angle, worldEntity.moveSpeed))
            if (dx == 0 &&
                dz == 0 &&
                angle == worldEntity.angle &&
                worldEntity.moveSpeed ==
                WorldEntityMoveSpeed.ZERO
            ) {
                updates[index] = WorldEntityUpdateType.Idle
            } else {
                updates[index] =
                    WorldEntityUpdateType.ActiveV1(
                        angle,
                        worldEntity.coordGrid,
                        worldEntity.moveSpeed,
                    )
            }
        }
    }

    private fun decodeHighResolutionV2(
        buffer: JagByteBuf,
        retained: MutableList<WorldEntityMovement>,
    ) {
        val count = buffer.g1()
        if (count < transmittedWorldEntityCount) {
            throw RuntimeException("dang")
        }
        if (count > transmittedWorldEntityCount) {
            throw RuntimeException("dang!")
        }
        this.transmittedWorldEntityCount = 0
        for (i in 0..<count) {
            val index = this.transmittedWorldEntity[i]
            val worldEntity = checkNotNull(this.worldEntity[index]) as WorldEntityV2
            val opcode = buffer.g1()
            val remove = opcode == 0
            if (remove) {
                this.worldEntity[index] = null
                updates[index] = WorldEntityUpdateType.HighResolutionToLowResolution
                retained += WorldEntityMovement(index, WorldEntityMovement.Command.Remove)
                continue
            }
            this.transmittedWorldEntity[this.transmittedWorldEntityCount++] = index
            if (opcode == 1) {
                updates[index] = WorldEntityUpdateType.Idle
                retained += WorldEntityMovement(index, WorldEntityMovement.Command.Idle())
                continue
            }
            val teleport = opcode == 3
            val delta = decodeCoordinateDelta(buffer)
            if (delta.widthCodes != 0) {
                val current = worldEntity.coordFine
                worldEntity.coordFine = CoordFine(current.x + delta.x, current.y + delta.y, current.z + delta.z)
                worldEntity.angle = (worldEntity.angle + delta.angle) and 2047
            }
            retained += WorldEntityMovement(index, WorldEntityMovement.Command.FineStep(opcode, delta))
            updates[index] =
                WorldEntityUpdateType.ActiveV2(
                    worldEntity.angle,
                    worldEntity.coordFine,
                    teleport,
                )
        }
    }

    private fun decodeHighResolutionV3(
        buffer: JagByteBuf,
        retained: MutableList<WorldEntityMovement>,
    ) {
        val count = buffer.g1()
        if (count < transmittedWorldEntityCount) {
            for (i in count..<transmittedWorldEntityCount) {
                val index = this.transmittedWorldEntity[i]
                this.worldEntity[index] = null
                earlyRemovals.add(index)
            }
        }
        if (count > transmittedWorldEntityCount) {
            throw RuntimeException("dang!")
        }
        this.transmittedWorldEntityCount = 0
        for (i in 0..<count) {
            val index = this.transmittedWorldEntity[i]
            val worldEntity = checkNotNull(this.worldEntity[index]) as WorldEntityV3
            val opcode = buffer.g1()
            val remove = opcode == 0
            if (remove) {
                this.worldEntity[index] = null
                updates[index] = WorldEntityUpdateType.HighResolutionToLowResolution
                retained += WorldEntityMovement(index, WorldEntityMovement.Command.Remove)
                continue
            }
            this.transmittedWorldEntity[this.transmittedWorldEntityCount++] = index
            if (opcode == 1) {
                updates[index] = WorldEntityUpdateType.Idle
                retained += WorldEntityMovement(index, WorldEntityMovement.Command.Idle())
                continue
            }
            val teleport = opcode == 3
            val delta = decodeCoordinateDelta(buffer)
            if (delta.widthCodes != 0) {
                val current = worldEntity.coordFine
                worldEntity.coordFine = CoordFine(current.x + delta.x, current.y + delta.y, current.z + delta.z)
                worldEntity.angle = (worldEntity.angle + delta.angle) and 2047
            }
            retained += WorldEntityMovement(index, WorldEntityMovement.Command.FineStep(opcode, delta))
            updates[index] =
                WorldEntityUpdateType.ActiveV2(
                    worldEntity.angle,
                    worldEntity.coordFine,
                    teleport,
                )
        }
    }

    private fun decodeHighResolutionV4(
        buffer: JagByteBuf,
        retained: MutableList<WorldEntityMovement>,
    ) {
        val count = buffer.g1()
        if (count < transmittedWorldEntityCount) {
            for (i in count..<transmittedWorldEntityCount) {
                val index = this.transmittedWorldEntity[i]
                this.worldEntity[index] = null
                earlyRemovals.add(index)
            }
        }
        if (count > transmittedWorldEntityCount) {
            throw RuntimeException("dang!")
        }
        this.transmittedWorldEntityCount = 0
        for (i in 0..<count) {
            val index = this.transmittedWorldEntity[i]
            val worldEntity = checkNotNull(this.worldEntity[index]) as WorldEntityV3
            val opcode = buffer.g1()
            val remove = opcode == 0
            if (remove) {
                this.worldEntity[index] = null
                updates[index] = WorldEntityUpdateType.HighResolutionToLowResolution
                retained += WorldEntityMovement(index, WorldEntityMovement.Command.Remove)
                continue
            }
            this.transmittedWorldEntity[this.transmittedWorldEntityCount++] = index
            if (opcode == 1) {
                val extendedInfo = decodeWorldEntityInfoExtendedInfoUnobfuscated(buffer)
                retained += WorldEntityMovement(index, WorldEntityMovement.Command.Idle(extendedInfo))
                if (extendedInfo.isEmpty()) {
                    updates[index] = WorldEntityUpdateType.Idle
                } else {
                    updates[index] = WorldEntityUpdateType.ExtendedInfoOnly(extendedInfo)
                }
                continue
            }
            val teleport = opcode == 3
            val delta = decodeCoordinateDelta(buffer)
            if (delta.widthCodes != 0) {
                val current = worldEntity.coordFine
                worldEntity.coordFine = CoordFine(current.x + delta.x, current.y + delta.y, current.z + delta.z)
                worldEntity.angle = (worldEntity.angle + delta.angle) and 2047
            }
            val extendedInfo = decodeWorldEntityInfoExtendedInfoUnobfuscated(buffer)
            retained += WorldEntityMovement(index, WorldEntityMovement.Command.FineStep(opcode, delta, extendedInfo))
            updates[index] =
                WorldEntityUpdateType.ActiveV3(
                    worldEntity.angle,
                    worldEntity.coordFine,
                    teleport,
                    extendedInfo,
                )
        }
    }

    private fun decodeHighResolutionV5(
        buffer: JagByteBuf,
        retained: MutableList<WorldEntityMovement>,
    ) {
        val count = buffer.g1()
        if (count < transmittedWorldEntityCount) {
            for (i in count..<transmittedWorldEntityCount) {
                val index = this.transmittedWorldEntity[i]
                this.worldEntity[index] = null
                earlyRemovals.add(index)
            }
        }
        if (count > transmittedWorldEntityCount) {
            throw RuntimeException("dang!")
        }
        this.transmittedWorldEntityCount = 0
        for (i in 0..<count) {
            val index = this.transmittedWorldEntity[i]
            val worldEntity = checkNotNull(this.worldEntity[index]) as WorldEntityV3
            val opcode = buffer.g1()
            val remove = opcode == 0
            if (remove) {
                this.worldEntity[index] = null
                updates[index] = WorldEntityUpdateType.HighResolutionToLowResolution
                retained += WorldEntityMovement(index, WorldEntityMovement.Command.Remove)
                continue
            }
            this.transmittedWorldEntity[this.transmittedWorldEntityCount++] = index
            if (opcode == 1) {
                val flags = buffer.g1()
                val extendedInfo = decodeWorldEntityInfoExtendedInfoObfuscated(buffer, flags)
                retained += WorldEntityMovement(index, WorldEntityMovement.Command.Idle(extendedInfo))
                if (extendedInfo.isEmpty()) {
                    updates[index] = WorldEntityUpdateType.Idle
                } else {
                    updates[index] = WorldEntityUpdateType.ExtendedInfoOnly(extendedInfo)
                }
                continue
            }
            val teleport = opcode == 3
            val delta = decodeCoordinateDelta(buffer)
            if (delta.widthCodes != 0) {
                val current = worldEntity.coordFine
                worldEntity.coordFine = CoordFine(current.x + delta.x, current.y + delta.y, current.z + delta.z)
                worldEntity.angle = (worldEntity.angle + delta.angle) and 2047
            }
            val flags = buffer.g1()
            val extendedInfo = decodeWorldEntityInfoExtendedInfoObfuscated(buffer, flags)
            retained += WorldEntityMovement(index, WorldEntityMovement.Command.FineStep(opcode, delta, extendedInfo))
            updates[index] =
                WorldEntityUpdateType.ActiveV3(
                    worldEntity.angle,
                    worldEntity.coordFine,
                    teleport,
                    extendedInfo,
                )
        }
    }

    private fun decodeWorldEntityInfoExtendedInfoUnobfuscated(buffer: JagByteBuf): List<ExtendedInfo> {
        val flags = buffer.g1()
        if (flags == 0) {
            return emptyList()
        }
        val blocks = mutableListOf<ExtendedInfo>()
        if (flags and 0x2 != 0) {
            val id = buffer.g2()
            val delay = buffer.g1()
            blocks += SequenceExtendedInfo(id, delay)
        }

        if (flags and 0x1 != 0) {
            blocks += EnabledOpsExtendedInfo(buffer.g1())
        }
        return blocks
    }

    private fun decodeWorldEntityInfoExtendedInfoObfuscated(
        buffer: JagByteBuf,
        flags: Int,
    ): List<ExtendedInfo> {
        if (flags == 0) {
            return emptyList()
        }
        val blocks = mutableListOf<ExtendedInfo>()
        if (flags and 0x2 != 0) {
            blocks += EnabledOpsExtendedInfo(buffer.g1Alt2())
        }
        if (flags and 0x1 != 0) {
            val id = buffer.g2Alt1()
            val delay = buffer.g1Alt3()
            blocks += SequenceExtendedInfo(id, delay)
        }
        return blocks
    }

    private fun decodeCoordinateDelta(buffer: JagByteBuf): WorldEntityCoordDelta {
        val widths = buffer.g1()
        return WorldEntityCoordDelta(
            widths,
            decodeAngledCoordFineComponent(buffer, widths, 0),
            decodeAngledCoordFineComponent(buffer, widths, 2),
            decodeAngledCoordFineComponent(buffer, widths, 4),
            decodeAngledCoordFineComponent(buffer, widths, 6),
        )
    }

    private fun decodeAngledCoordFineComponent(
        buffer: JagByteBuf,
        bitpackedOpcode: Int,
        shift: Int,
    ): Int {
        val opcode = (bitpackedOpcode shr shift) and 0x3
        return when (opcode) {
            3 -> buffer.g4()
            2 -> buffer.g2s()
            1 -> buffer.g1s()
            else -> 0
        }
    }

    private fun decodeLowResolutionV1(
        buffer: JagByteBuf,
        baseCoord: CoordGrid,
    ) {
        while (buffer.isReadable(10)) {
            val index = buffer.g2()
            this.transmittedWorldEntity[this.transmittedWorldEntityCount++] = index
            val sizeX = buffer.g1() * 8
            val sizeZ = buffer.g1() * 8
            val xInBuildArea = buffer.g1()
            val zInBuildArea = buffer.g1()
            val angle = buffer.g2()
            val unknownProperty = buffer.g2()
            val coord = CoordGrid(baseCoord.level, baseCoord.x + xInBuildArea, baseCoord.z + zInBuildArea)
            val worldEntity =
                WorldEntityV1(
                    index,
                    sizeX,
                    sizeZ,
                    unknownProperty,
                    coord,
                    angle,
                    WorldEntityMoveSpeed.ZERO,
                )
            this.worldEntity[index] = worldEntity
            this.updates[index] =
                WorldEntityUpdateType.LowResolutionToHighResolutionV1(
                    sizeX,
                    sizeZ,
                    angle,
                    unknownProperty,
                    coord,
                )
        }
    }

    private fun decodeLowResolutionV2(
        buffer: JagByteBuf,
        baseCoord: CoordGrid,
        version: Int,
    ) {
        while (buffer.isReadable(10)) {
            val index = buffer.g2()
            this.transmittedWorldEntity[this.transmittedWorldEntityCount++] = index
            val sizeX = buffer.g1() * 8
            val sizeZ = buffer.g1() * 8
            val level = buffer.g1s()
            var coordFine = CoordFine(0, 0, 0)
            var angle = 0
            val delta = decodeCoordinateDelta(buffer)
            if (delta.widthCodes != 0) {
                val deltaX = delta.x
                val deltaY = delta.y
                val deltaZ = delta.z
                angle = delta.angle
                coordFine = CoordFine(coordFine.x + deltaX, coordFine.y + deltaY, coordFine.z + deltaZ)
            }
            coordFine =
                CoordFine(
                    (baseCoord.x shl 7) + coordFine.x,
                    coordFine.y,
                    (baseCoord.z shl 7) + coordFine.z,
                )
            val centerFineOffsetX = if (version >= 4) buffer.g2s() else null
            val centerFineOffsetZ = if (version >= 4) buffer.g2s() else null
            val worldEntity =
                WorldEntityV2(
                    index,
                    sizeX,
                    sizeZ,
                    coordFine,
                    angle,
                    level,
                    centerFineOffsetX,
                    centerFineOffsetZ,
                )
            this.worldEntity[index] = worldEntity
            this.updates[index] =
                WorldEntityUpdateType.LowResolutionToHighResolutionV2(
                    sizeX,
                    sizeZ,
                    angle,
                    coordFine,
                    level,
                    centerFineOffsetX,
                    centerFineOffsetZ,
                    delta,
                )
        }
    }

    private fun decodeLowResolutionV3(
        buffer: JagByteBuf,
        baseCoord: CoordGrid,
    ) {
        while (buffer.isReadable(10)) {
            val index = buffer.g2()
            this.transmittedWorldEntity[this.transmittedWorldEntityCount++] = index
            val sizeX = buffer.g1() * 8
            val sizeZ = buffer.g1() * 8
            val id = buffer.g2()
            var coordFine = CoordFine(0, 0, 0)
            var angle = 0
            val delta = decodeCoordinateDelta(buffer)
            if (delta.widthCodes != 0) {
                val deltaX = delta.x
                val deltaY = delta.y
                val deltaZ = delta.z
                angle = delta.angle
                coordFine = CoordFine(coordFine.x + deltaX, coordFine.y + deltaY, coordFine.z + deltaZ)
            }
            coordFine =
                CoordFine(
                    (baseCoord.x shl 7) + coordFine.x,
                    coordFine.y,
                    (baseCoord.z shl 7) + coordFine.z,
                )
            val priority = buffer.g1()
            val worldEntity =
                WorldEntityV3(
                    index,
                    id,
                    sizeX,
                    sizeZ,
                    priority,
                    coordFine,
                    angle,
                )
            this.worldEntity[index] = worldEntity
            this.updates[index] =
                WorldEntityUpdateType.LowResolutionToHighResolutionV3(
                    id,
                    sizeX,
                    sizeZ,
                    angle,
                    priority,
                    coordFine,
                    delta,
                )
        }
    }

    private fun decodeLowResolutionV4(
        buffer: JagByteBuf,
        baseCoord: CoordGrid,
    ) {
        while (buffer.isReadable) {
            val index = buffer.g2()
            this.transmittedWorldEntity[this.transmittedWorldEntityCount++] = index
            val sizeX = buffer.g1() * 8
            val sizeZ = buffer.g1() * 8
            val id = buffer.g2()
            var coordFine = CoordFine(0, 0, 0)
            var angle = 0
            val delta = decodeCoordinateDelta(buffer)
            if (delta.widthCodes != 0) {
                val deltaX = delta.x
                val deltaY = delta.y
                val deltaZ = delta.z
                angle = delta.angle
                coordFine = CoordFine(coordFine.x + deltaX, coordFine.y + deltaY, coordFine.z + deltaZ)
            }
            coordFine =
                CoordFine(
                    (baseCoord.x shl 7) + coordFine.x,
                    coordFine.y,
                    (baseCoord.z shl 7) + coordFine.z,
                )
            val priority = buffer.g1()
            val worldEntity =
                WorldEntityV3(
                    index,
                    id,
                    sizeX,
                    sizeZ,
                    priority,
                    coordFine,
                    angle,
                )
            val extendedInfo = decodeWorldEntityInfoExtendedInfoUnobfuscated(buffer)
            this.worldEntity[index] = worldEntity
            this.updates[index] =
                WorldEntityUpdateType.LowResolutionToHighResolutionV4(
                    id,
                    sizeX,
                    sizeZ,
                    angle,
                    priority,
                    coordFine,
                    extendedInfo,
                    delta,
                )
        }
    }

    private fun decodeLowResolutionV5(
        buffer: JagByteBuf,
        baseCoord: CoordGrid,
    ) {
        while (buffer.isReadable) {
            val index = buffer.g2()
            // Note: If serverVersion < 237, add +1 to index
            this.transmittedWorldEntity[this.transmittedWorldEntityCount++] = index
            val id = buffer.g2sAlt1()
            val priority = buffer.g1Alt3()
            val packedSize = buffer.g1Alt3()
            val extendedInfoFlags = buffer.g1Alt3()

            var coordFine = CoordFine(0, 0, 0)
            var angle = 0
            val delta = decodeCoordinateDelta(buffer)
            if (delta.widthCodes != 0) {
                val deltaX = delta.x
                val deltaY = delta.y
                val deltaZ = delta.z
                angle = delta.angle
                coordFine = CoordFine(coordFine.x + deltaX, coordFine.y + deltaY, coordFine.z + deltaZ)
            }
            coordFine =
                CoordFine(
                    (baseCoord.x shl 7) + coordFine.x,
                    coordFine.y,
                    (baseCoord.z shl 7) + coordFine.z,
                )

            val sizeX = (packedSize ushr 4 and 0xF) * 8
            val sizeZ = (packedSize and 0xF) * 8
            val worldEntity =
                WorldEntityV3(
                    index,
                    id,
                    sizeX,
                    sizeZ,
                    priority,
                    coordFine,
                    angle,
                )
            val extendedInfo = decodeWorldEntityInfoExtendedInfoObfuscated(buffer, extendedInfoFlags)
            this.worldEntity[index] = worldEntity
            this.updates[index] =
                WorldEntityUpdateType.LowResolutionToHighResolutionV4(
                    id,
                    sizeX,
                    sizeZ,
                    angle,
                    priority,
                    coordFine,
                    extendedInfo,
                    delta,
                )
        }
    }

    @Suppress("unused")
    private class WorldEntityV1(
        val index: Int,
        val sizeX: Int,
        val sizeZ: Int,
        val unknownProperty: Int,
        var coordGrid: CoordGrid,
        var angle: Int,
        var moveSpeed: WorldEntityMoveSpeed,
    )

    @Suppress("unused")
    private class WorldEntityV2(
        val index: Int,
        val sizeX: Int,
        val sizeZ: Int,
        var coordFine: CoordFine,
        var angle: Int,
        val level: Int,
        val centerFineOffsetX: Int?,
        val centerFineOffsetZ: Int?,
    )

    @Suppress("unused")
    private class WorldEntityV3(
        val index: Int,
        val id: Int,
        val sizeX: Int,
        val sizeZ: Int,
        val priority: Int,
        var coordFine: CoordFine,
        var angle: Int,
    )
}
