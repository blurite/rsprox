package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocCustomise
import kotlin.math.roundToInt

private const val ROTATION_FLAG = 0x01
private const val TRANSLATION_X_FLAG = 0x02
private const val TRANSLATION_Y_FLAG = 0x04
private const val TRANSLATION_Z_FLAG = 0x08
private const val UNIFORM_SCALE_FLAG = 0x10
private const val SCALE_X_FLAG = 0x20
private const val SCALE_Y_FLAG = 0x40
private const val SCALE_Z_FLAG = 0x80
private const val QUATERNION_MULTIPLIER = 32768
private const val SCALE_MULTIPLIER = 128

public fun JagByteBuf.writeLocationTransform(
    rotationX: Float,
    rotationY: Float,
    rotationZ: Float,
    rotationW: Float,
    translationX: Float,
    translationY: Float,
    translationZ: Float,
    scaleX: Float,
    scaleY: Float,
    scaleZ: Float,
) {
    var flags = 0
    if (rotationX != 0f || rotationY != 0f || rotationZ != 0f || rotationW != 1f) flags = flags or ROTATION_FLAG
    if (translationX != 0f) flags = flags or TRANSLATION_X_FLAG
    if (translationY != 0f) flags = flags or TRANSLATION_Y_FLAG
    if (translationZ != 0f) flags = flags or TRANSLATION_Z_FLAG
    if (scaleX == scaleY && scaleY == scaleZ && scaleX != 1f) {
        flags = flags or UNIFORM_SCALE_FLAG
    } else {
        if (scaleX != 1f) flags = flags or SCALE_X_FLAG
        if (scaleY != 1f) flags = flags or SCALE_Y_FLAG
        if (scaleZ != 1f) flags = flags or SCALE_Z_FLAG
    }
    p1(flags)
    if (flags and ROTATION_FLAG != 0) {
        p2((-rotationX * QUATERNION_MULTIPLIER).roundToInt())
        p2((rotationY * QUATERNION_MULTIPLIER).roundToInt())
        p2((-rotationZ * QUATERNION_MULTIPLIER).roundToInt())
        p2((rotationW * QUATERNION_MULTIPLIER).roundToInt())
    }
    if (flags and TRANSLATION_X_FLAG != 0) p2(translationX.roundToInt())
    if (flags and TRANSLATION_Y_FLAG != 0) p2(-translationY.roundToInt())
    if (flags and TRANSLATION_Z_FLAG != 0) p2(translationZ.roundToInt())
    if (flags and UNIFORM_SCALE_FLAG != 0) p2((scaleX * SCALE_MULTIPLIER).roundToInt())
    if (flags and SCALE_X_FLAG != 0) p2((scaleX * SCALE_MULTIPLIER).roundToInt())
    if (flags and SCALE_Y_FLAG != 0) p2((scaleY * SCALE_MULTIPLIER).roundToInt())
    if (flags and SCALE_Z_FLAG != 0) p2((scaleZ * SCALE_MULTIPLIER).roundToInt())
}

public fun JagByteBuf.writeLocationCustomisation(
    message: LocCustomise,
    flags: Int,
) {
    if (flags and 1 != 0) return
    if (flags and 2 != 0) {
        writeReplacementList(requireNotNull(message.models), ::p4)
    }
    if (flags and 4 != 0) {
        writeReplacementList(requireNotNull(message.recolours), ::p2)
    }
    if (flags and 8 != 0) {
        writeReplacementList(requireNotNull(message.retextures), ::p2)
    }
}

private inline fun JagByteBuf.writeReplacementList(
    entries: IntArray,
    write: (Int) -> JagByteBuf,
) {
    require(entries.size <= UByte.MAX_VALUE.toInt()) { "Too many location replacements" }
    p1(entries.size)
    for (entry in entries) {
        write(entry)
    }
}
