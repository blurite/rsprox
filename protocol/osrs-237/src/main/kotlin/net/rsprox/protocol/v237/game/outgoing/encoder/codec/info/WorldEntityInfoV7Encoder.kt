package net.rsprox.protocol.v237.game.outgoing.encoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.common.CoordFine
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.encodePayload
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.EnabledOpsExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityCoordDelta
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV7
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityMovement
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityUpdateType
import net.rsprox.protocol.v237.game.outgoing.decoder.prot.GameServerProt

/** Encodes consecutive world entity updates for one world, starting with an empty entity list. */
public class WorldEntityInfoV7Encoder {
    private var entities: Map<Int, Entity> = emptyMap()

    /** Returns the payload using the same build-area origin that the decoder uses for this tick. */
    public fun encode(
        message: WorldEntityInfoV7,
        baseCoord: CoordGrid,
    ): ByteArray {
        require(message.earlyRemovals.size <= entities.size) { "Too many early world entity removals" }
        val retained = entities.keys.take(entities.size - message.earlyRemovals.size)
        require(message.earlyRemovals == (entities.keys - retained.toSet())) {
            "Early removals must be a suffix of the previous entity list"
        }
        val additions = message.updates.filterValues { it is WorldEntityUpdateType.LowResolutionToHighResolutionV4 }
        require(message.additionOrder.size == additions.size && message.additionOrder.toSet() == additions.keys) {
            "Invalid world entity addition order"
        }
        require(message.updates.keys == (retained + additions.keys).toSet()) {
            "World entity update does not match the previous list"
        }
        val recordedCommands = message.retained.associateBy { it.index }
        val next = LinkedHashMap<Int, Entity>()
        val payload =
            encodePayload(GameServerProt.WORLDENTITY_INFO_V7) { buffer ->
                buffer.p1(retained.size)
                for (index in retained) {
                    val previous = entities.getValue(index)
                    when (val update = message.updates.getValue(index)) {
                        WorldEntityUpdateType.HighResolutionToLowResolution,
                        is WorldEntityUpdateType.LowResolutionToHighResolutionV4,
                        -> buffer.p1(0)
                        WorldEntityUpdateType.Idle -> {
                            buffer.p1(1)
                            buffer.p1(0)
                            next[index] = previous
                        }
                        is WorldEntityUpdateType.ExtendedInfoOnly -> {
                            buffer.p1(1)
                            buffer.writeExtendedInfo(update.extendedInfo)
                            next[index] = previous
                        }
                        is WorldEntityUpdateType.ActiveV3 -> {
                            val command = recordedCommands[index]?.command as? WorldEntityMovement.Command.FineStep
                            buffer.p1(if (update.teleport) 3 else 2)
                            buffer.writeDelta(
                                update.coordFine,
                                previous.coord,
                                (update.angle - previous.angle) and 2047,
                                command?.delta,
                                wrappedAngle = true,
                            )
                            buffer.writeExtendedInfo(update.extendedInfo)
                            next[index] = Entity(update.coordFine, update.angle)
                        }
                        else -> throw IllegalArgumentException(
                            "Update ${update::class.simpleName} is unavailable in revision 237",
                        )
                    }
                }
                val origin = CoordFine(baseCoord.x shl 7, 0, baseCoord.z shl 7)
                for (index in message.additionOrder) {
                    val addition = additions.getValue(index) as WorldEntityUpdateType.LowResolutionToHighResolutionV4
                    require(index in 0..<4096) { "World entity index out of range" }
                    require(
                        addition.sizeX in 0..120 &&
                            addition.sizeZ in 0..120 &&
                            addition.sizeX % 8 == 0 &&
                            addition.sizeZ % 8 == 0,
                    ) {
                        "World entity size must be in whole zones"
                    }
                    val extended = EntityExtendedInfo(addition.extendedInfo)
                    buffer.p2(index)
                    buffer.p2Alt1(addition.id)
                    buffer.p1Alt3(addition.priority)
                    buffer.p1Alt3((addition.sizeX / 8 shl 4) or (addition.sizeZ / 8))
                    buffer.p1Alt3(extended.flags)
                    require(addition.coordFine.x >= origin.x && addition.coordFine.z >= origin.z) {
                        "World entity addition is outside the build area origin"
                    }
                    buffer.writeDelta(addition.coordFine, origin, addition.angle, addition.coordinateDelta)
                    extended.writeFields(buffer)
                    next[index] = Entity(addition.coordFine, addition.angle)
                }
                require(next.size <= MAX_ENTITIES) { "Too many world entities" }
            }
        entities = next
        return payload
    }

    private data class Entity(
        val coord: CoordFine,
        val angle: Int,
    )

    private companion object {
        private const val MAX_ENTITIES = 25
    }
}

private fun JagByteBuf.writeDelta(
    coord: CoordFine,
    origin: CoordFine,
    angle: Int,
    recorded: WorldEntityCoordDelta?,
    wrappedAngle: Boolean = false,
) {
    val dx = coord.x - origin.x
    val dy = coord.y - origin.y
    val dz = coord.z - origin.z
    val recordedAngle = if (wrappedAngle) recorded?.angle?.and(2047) else recorded?.angle
    val matchingDelta = recorded?.takeIf { it.x == dx && it.y == dy && it.z == dz && recordedAngle == angle }
    val components = intArrayOf(dx, dy, dz, matchingDelta?.angle ?: angle)
    val widths =
        matchingDelta?.widthCodes
            ?: components.foldIndexed(0) { index, mask, value -> mask or (deltaWidth(value) shl (index * 2)) }
    p1(widths)
    for ((index, value) in components.withIndex()) {
        when ((widths ushr (index * 2)) and 0x3) {
            1 -> p1(value)
            2 -> p2(value)
            3 -> p4(value)
        }
    }
}

private fun deltaWidth(value: Int): Int =
    when (value) {
        0 -> 0
        in Byte.MIN_VALUE..Byte.MAX_VALUE -> 1
        in Short.MIN_VALUE..Short.MAX_VALUE -> 2
        else -> 3
    }

private fun JagByteBuf.writeExtendedInfo(blocks: List<ExtendedInfo>) {
    val extended = EntityExtendedInfo(blocks)
    p1(extended.flags)
    extended.writeFields(this)
}

private class EntityExtendedInfo(
    blocks: List<ExtendedInfo>,
) {
    private var ops: EnabledOpsExtendedInfo? = null
    private var sequence: SequenceExtendedInfo? = null
    val flags: Int get() = (ops != null).toFlag(0x2) or (sequence != null).toFlag(0x1)

    init {
        for (block in blocks) {
            when (block) {
                is EnabledOpsExtendedInfo -> {
                    require(ops == null) { "Duplicate world entity options" }
                    ops = block
                }
                is SequenceExtendedInfo -> {
                    require(sequence == null) { "Duplicate world entity sequence" }
                    sequence = block
                }
                else -> throw IllegalArgumentException(
                    "Unsupported world entity extended info ${block::class.simpleName}",
                )
            }
        }
    }

    fun writeFields(buffer: JagByteBuf) {
        ops?.let { buffer.p1Alt2(it.value) }
        sequence?.let {
            buffer.p2Alt1(it.id)
            buffer.p1Alt3(it.delay)
        }
    }
}

private fun Boolean.toFlag(mask: Int): Int {
    return if (this) mask else 0
}
