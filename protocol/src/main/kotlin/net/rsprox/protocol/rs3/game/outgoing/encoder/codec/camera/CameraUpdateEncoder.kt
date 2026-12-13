package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CameraUpdate
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CameraUpdate.Controller
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CameraUpdate.EffectPayload
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CameraUpdate.Setting
import net.rsprox.protocol.toInt

@Consistent
public class CameraUpdateEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CameraUpdate> {
    override fun encode(
        buffer: JagByteBuf,
        message: CameraUpdate,
    ) {
        val flags = message.headerFlags
        buffer.p1(flags)
        if (flags and LOOK_MODE_FLAG != 0) {
            buffer.p1(requireNotNull(message.lookMode))
        }
        if (flags and POSITION_MODE_FLAG != 0) {
            buffer.p1(requireNotNull(message.positionMode))
        }
        if (flags and SETTINGS_FLAG != 0) {
            val mask = requireNotNull(message.settingsMask)
            buffer.p2(mask)
            require(message.settings.map(Setting::bit) == (0..LAST_SETTING_BIT).filter { mask and (1 shl it) != 0 })
            for (setting in message.settings) {
                writeSetting(buffer, setting)
            }
        }
        message.lookPayload?.let { writeController(buffer, it) }
        message.positionPayload?.let { writeController(buffer, it) }
    }

    private fun writeSetting(
        buffer: JagByteBuf,
        setting: Setting,
    ) {
        when (setting) {
            is Setting.Vector -> buffer.writeVector(setting.value)
            is Setting.Pair -> {
                buffer.p4(setting.first.toRawBits())
                buffer.p4(setting.second.toRawBits())
            }
            is Setting.ByteValue -> buffer.p1(setting.value)
            is Setting.Reserved -> buffer.p4(setting.value)
            is Setting.Effects -> {
                require(setting.updates.size <= UByte.MAX_VALUE.toInt())
                buffer.p1(setting.updates.size)
                for (update in setting.updates) {
                    writeEffect(buffer, update)
                }
            }
            is Setting.ShortFloat -> {
                buffer.p2(setting.parameter)
                buffer.p4(setting.value.toRawBits())
            }
            is Setting.Motion -> {
                buffer.writeVector(setting.firstVector)
                buffer.writeVector(setting.secondVector)
                buffer.p4(setting.first.toRawBits())
                buffer.p4(setting.second.toRawBits())
            }
            is Setting.FloatValue -> buffer.p4(setting.value.toRawBits())
        }
    }

    private fun writeEffect(
        buffer: JagByteBuf,
        update: CameraUpdate.EffectUpdate,
    ) {
        buffer.p1(update.operation)
        buffer.p1(update.id)
        if (update.operation == REMOVE_EFFECT) {
            require(update.suppliedSubtype == null && update.payload == null)
            return
        }
        buffer.p1(requireNotNull(update.suppliedSubtype))
        when (val payload = update.payload) {
            is EffectPayload.Axis -> {
                buffer.p1(payload.axis)
                buffer.p4(payload.first.toRawBits())
                buffer.p4(payload.second.toRawBits())
            }
            is EffectPayload.Scalar -> buffer.p4(payload.value.toRawBits())
            null -> Unit
        }
    }

    private fun writeController(
        buffer: JagByteBuf,
        controller: Controller,
    ) {
        when (controller) {
            is Controller.Coordinate -> buffer.writeVector(controller.value)
            is Controller.ActorLook -> {
                buffer.p1(controller.targetKind)
                buffer.p2(controller.targetIndex)
                buffer.writeVector(controller.offset)
                buffer.p1(controller.enabled.toInt())
            }
            is Controller.ActorPosition -> {
                buffer.p1(controller.targetKind)
                buffer.p2(controller.targetIndex)
                buffer.writeVector(controller.offset)
                buffer.writeQuaternion(controller.rotation)
                buffer.p1(controller.enabled.toInt())
                buffer.p2(controller.parameter)
                buffer.p2(controller.duration)
            }
            is Controller.Rotation -> buffer.writeQuaternion(controller.value)
            is Controller.Path -> buffer.writeSpline(controller.spline)
            is Controller.Paths -> {
                require(controller.entries.size <= UByte.MAX_VALUE.toInt())
                buffer.p1(controller.entries.size)
                for (entry in controller.entries) {
                    buffer.writeSpline(entry.spline)
                    buffer.p4(entry.factor.toRawBits())
                }
                for (parameters in controller.parameters) {
                    for (parameter in parameters) {
                        buffer.p4(parameter.toRawBits())
                    }
                }
            }
        }
    }

    private fun JagByteBuf.writeSpline(spline: CameraUpdate.Spline) {
        require(spline.points.size == maxOf(spline.pointCount, MIN_SPLINE_POINT_COUNT))
        pSmart1or2(spline.pointCount)
        for (point in spline.points) {
            writeVector(point.point)
            writeVector(point.control)
            p4(point.weight.toRawBits())
        }
    }

    private fun JagByteBuf.writeVector(vector: CameraUpdate.Vector3) {
        p4(vector.x.toRawBits())
        p4(vector.y.toRawBits())
        p4(vector.z.toRawBits())
    }

    private fun JagByteBuf.writeQuaternion(quaternion: CameraUpdate.Quaternion) {
        p4(quaternion.x.toRawBits())
        p4(quaternion.y.toRawBits())
        p4(quaternion.z.toRawBits())
        p4(quaternion.w.toRawBits())
    }

    private companion object {
        const val LOOK_MODE_FLAG = 0x08
        const val POSITION_MODE_FLAG = 0x10
        const val SETTINGS_FLAG = 0x80
        const val LAST_SETTING_BIT = 14
        const val REMOVE_EFFECT = 0
        const val MIN_SPLINE_POINT_COUNT = 2
    }
}
