package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CameraUpdate
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CameraUpdate.Controller
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CameraUpdate.EffectPayload
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CameraUpdate.Setting
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.session.attribute

@Consistent
internal class CameraUpdateDecoder : ProxyMessageDecoder<CameraUpdate> {
    override val prot: ClientProt = GameServerProt.CAMERA_UPDATE

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): CameraUpdate {
        val previous = session.cameraState ?: State()
        var lookReader = previous.lookReader
        var positionReader = previous.positionReader
        val effects = previous.effects.toMutableMap()
        val flags = buffer.g1()
        val lookMode = if (flags and LOOK_MODE_FLAG != 0) buffer.g1() else null
        val positionMode = if (flags and POSITION_MODE_FLAG != 0) buffer.g1() else null
        // Unknown mode IDs retain the previous native reader object.
        if (lookMode != null && lookMode in LOOK_MODES) lookReader = lookMode
        if (positionMode != null && positionMode in POSITION_MODES) positionReader = positionMode
        val mask = if (flags and SETTINGS_FLAG != 0) buffer.g2() else null
        val settings =
            buildList {
                if (mask != null) {
                    for (bit in FIRST_SETTING_BIT..LAST_SETTING_BIT) {
                        if (mask and (1 shl bit) == 0) continue
                        add(readSetting(buffer, bit, effects))
                    }
                }
            }
        val look =
            if (flags and LOOK_PAYLOAD_FLAG != 0 && lookReader != null) {
                readLookController(buffer, lookReader)
            } else {
                null
            }
        val position =
            if (flags and POSITION_PAYLOAD_FLAG != 0 && positionReader != null) {
                readPositionController(buffer, positionReader)
            } else {
                null
            }
        require(buffer.readableBytes() == 0) { "CAMERA_UPDATE has ${buffer.readableBytes()} unexpected bytes" }
        // Failed/truncated packets must not poison the next packet's state, nor another session.
        session.cameraState = State(lookReader, positionReader, effects)
        return CameraUpdate(flags, lookMode, positionMode, mask, settings, look, position)
    }

    private fun readSetting(
        buffer: JagByteBuf,
        bit: Int,
        effects: MutableMap<Int, Int>,
    ): Setting {
        return when (bit) {
            in FIRST_SETTING_BIT..LINEAR_ACCELERATION_LAST_BIT -> Setting.Vector(bit, vector(buffer))
            CLIP_PLANES_BIT, FIELD_OF_VIEW_BIT -> Setting.Pair(bit, float(buffer), float(buffer))
            PROJECTION_MODE_BIT, COLLISION_FLAGS_BIT, LINEAR_MOVEMENT_MODE_BIT -> Setting.ByteValue(bit, buffer.g1())
            RESERVED_SETTING_BIT -> Setting.Reserved(buffer.g4())
            EFFECTS_BIT -> Setting.Effects(List(buffer.g1()) { readEffect(buffer, effects) })
            TRAIL_DISTANCE_BIT -> Setting.ShortFloat(buffer.g2(), float(buffer))
            SPRING_PROPERTIES_BIT -> Setting.Motion(vector(buffer), vector(buffer), float(buffer), float(buffer))
            ANGULAR_LOOK_INTERPOLANT_BIT, ANGULAR_POSITION_INTERPOLANT_BIT -> Setting.FloatValue(bit, float(buffer))
            else -> error("Unexpected camera setting bit $bit")
        }
    }

    private fun readEffect(
        buffer: JagByteBuf,
        effects: MutableMap<Int, Int>,
    ): CameraUpdate.EffectUpdate {
        val operation = buffer.g1()
        val id = buffer.g1()
        if (operation == REMOVE_EFFECT) {
            effects.remove(id)
            return CameraUpdate.EffectUpdate(operation, id, null, null, null)
        }
        val suppliedSubtype = buffer.g1()
        val subtype = effects[id] ?: suppliedSubtype
        val payload =
            when (subtype) {
                SHAKE_EFFECT -> EffectPayload.Axis(buffer.g1(), float(buffer), float(buffer))
                TILT_EFFECT -> EffectPayload.Scalar(float(buffer))
                else -> null
            }
        if (payload != null) effects[id] = subtype
        return CameraUpdate.EffectUpdate(operation, id, suppliedSubtype, subtype, payload)
    }

    private fun readLookController(
        buffer: JagByteBuf,
        mode: Int,
    ): Controller {
        return when (mode) {
            POINT_MODE -> Controller.Coordinate(vector(buffer))
            ENTITY_MODE -> Controller.ActorLook(buffer.g1(), buffer.g2(), vector(buffer), buffer.g1() == 1)
            LOOK_ORIENTATION_MODE -> Controller.Rotation(quaternion(buffer))
            LOOK_MATCH_POSITION_MODE -> Controller.Path(spline(buffer))
            else -> readPaths(buffer, subtype = mode / 2)
        }
    }

    private fun readPositionController(
        buffer: JagByteBuf,
        mode: Int,
    ): Controller {
        return when (mode) {
            POINT_MODE -> Controller.Coordinate(vector(buffer))
            ENTITY_MODE ->
                Controller.ActorPosition(
                    targetKind = buffer.g1(),
                    targetIndex = buffer.g2(),
                    offset = vector(buffer),
                    rotation = quaternion(buffer),
                    enabled = buffer.g1() == 1,
                    parameter = buffer.g2(),
                    duration = buffer.g2(),
                )
            else -> readPaths(buffer, subtype = mode - 1)
        }
    }

    private fun readPaths(
        buffer: JagByteBuf,
        subtype: Int,
    ): Controller.Paths {
        val entries = List(buffer.g1()) { CameraUpdate.PathEntry(spline(buffer), float(buffer)) }
        val parameterCount =
            when (subtype) {
                ACCELERATION_PATH_SUBTYPE -> 0
                GRADIENT_PATH_SUBTYPE -> 3
                else -> 2
            }
        val parameters =
            if (parameterCount == 0) {
                emptyList()
            } else {
                List(entries.size) { List(parameterCount) { float(buffer) } }
            }
        return Controller.Paths(subtype, entries, parameters)
    }

    private fun spline(buffer: JagByteBuf): CameraUpdate.Spline {
        val count = buffer.gSmart1or2()
        val points =
            List(maxOf(count, MIN_SPLINE_POINT_COUNT)) {
                CameraUpdate.SplinePoint(vector(buffer), vector(buffer), float(buffer))
            }
        return CameraUpdate.Spline(count, points)
    }

    private fun vector(buffer: JagByteBuf): CameraUpdate.Vector3 {
        return CameraUpdate.Vector3(float(buffer), float(buffer), float(buffer))
    }

    private fun quaternion(buffer: JagByteBuf): CameraUpdate.Quaternion {
        return CameraUpdate.Quaternion(float(buffer), float(buffer), float(buffer), float(buffer))
    }

    private fun float(buffer: JagByteBuf): Float {
        return Float.fromBits(buffer.g4())
    }

    private data class State(
        val lookReader: Int? = null,
        val positionReader: Int? = null,
        val effects: Map<Int, Int> = emptyMap(),
    )

    private companion object {
        const val LOOK_MODE_FLAG = 0x08
        const val POSITION_MODE_FLAG = 0x10
        const val LOOK_PAYLOAD_FLAG = 0x20
        const val POSITION_PAYLOAD_FLAG = 0x40
        const val SETTINGS_FLAG = 0x80

        const val FIRST_SETTING_BIT = 0
        const val LINEAR_ACCELERATION_LAST_BIT = 3
        const val CLIP_PLANES_BIT = 4
        const val FIELD_OF_VIEW_BIT = 5
        const val PROJECTION_MODE_BIT = 6
        const val RESERVED_SETTING_BIT = 7
        const val COLLISION_FLAGS_BIT = 8
        const val EFFECTS_BIT = 9
        const val TRAIL_DISTANCE_BIT = 10
        const val LINEAR_MOVEMENT_MODE_BIT = 11
        const val SPRING_PROPERTIES_BIT = 12
        const val ANGULAR_LOOK_INTERPOLANT_BIT = 13
        const val ANGULAR_POSITION_INTERPOLANT_BIT = 14
        const val LAST_SETTING_BIT = ANGULAR_POSITION_INTERPOLANT_BIT

        const val REMOVE_EFFECT = 0
        const val SHAKE_EFFECT = 0
        const val TILT_EFFECT = 1

        const val POINT_MODE = 0
        const val ENTITY_MODE = 1
        const val LOOK_ORIENTATION_MODE = 3
        const val LOOK_MATCH_POSITION_MODE = 5
        const val ACCELERATION_PATH_SUBTYPE = 1
        const val GRADIENT_PATH_SUBTYPE = 2
        const val MIN_SPLINE_POINT_COUNT = 2

        val LOOK_MODES = POINT_MODE..6
        val POSITION_MODES = POINT_MODE..4

        var Session.cameraState: State? by attribute()
    }
}
