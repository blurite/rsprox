package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone

import net.rsprot.buffer.JagByteBuf

public class LocTransform internal constructor(
    public val rotationX: Float,
    public val rotationY: Float,
    public val rotationZ: Float,
    public val rotationW: Float,
    public val translationX: Float,
    public val translationY: Float,
    public val translationZ: Float,
    public val scaleX: Float,
    public val scaleY: Float,
    public val scaleZ: Float,
)

public fun JagByteBuf.readLocTransform(hasExtendedTransform: Boolean): LocTransform {
    if (!hasExtendedTransform) {
        return IDENTITY_TRANSFORM
    }

    val flags = g1()
    val hasRotation = flags and ROTATION_FLAG != 0
    val rotationX = if (hasRotation) -(g2s() * QUATERNION_UNIT) else 0f
    val rotationY = if (hasRotation) g2s() * QUATERNION_UNIT else 0f
    val rotationZ = if (hasRotation) -(g2s() * QUATERNION_UNIT) else 0f
    val rotationW = if (hasRotation) g2s() * QUATERNION_UNIT else 1f
    val translationX = if (flags and TRANSLATION_X_FLAG != 0) g2s().toFloat() else 0f
    val translationY = if (flags and TRANSLATION_Y_FLAG != 0) -g2s().toFloat() else 0f
    val translationZ = if (flags and TRANSLATION_Z_FLAG != 0) g2s().toFloat() else 0f

    // Uniform scaling takes precedence over the per-axis flags.
    val uniformScale = if (flags and UNIFORM_SCALE_FLAG != 0) g2s() * SCALE_UNIT else null
    val scaleX = uniformScale ?: readLocScale(flags, SCALE_X_FLAG)
    val scaleY = uniformScale ?: readLocScale(flags, SCALE_Y_FLAG)
    val scaleZ = uniformScale ?: readLocScale(flags, SCALE_Z_FLAG)

    return LocTransform(
        rotationX = rotationX,
        rotationY = rotationY,
        rotationZ = rotationZ,
        rotationW = rotationW,
        translationX = translationX,
        translationY = translationY,
        translationZ = translationZ,
        scaleX = scaleX,
        scaleY = scaleY,
        scaleZ = scaleZ,
    )
}

private fun JagByteBuf.readLocScale(
    flags: Int,
    mask: Int,
): Float {
    return if (flags and mask != 0) g2s() * SCALE_UNIT else 1f
}

private const val ROTATION_FLAG = 0x01
private const val TRANSLATION_X_FLAG = 0x02
private const val TRANSLATION_Y_FLAG = 0x04
private const val TRANSLATION_Z_FLAG = 0x08
private const val UNIFORM_SCALE_FLAG = 0x10
private const val SCALE_X_FLAG = 0x20
private const val SCALE_Y_FLAG = 0x40
private const val SCALE_Z_FLAG = 0x80
private const val QUATERNION_UNIT = 1f / 32768
private const val SCALE_UNIT = 1f / 128

private val IDENTITY_TRANSFORM =
    LocTransform(
        rotationX = 0f,
        rotationY = 0f,
        rotationZ = 0f,
        rotationW = 1f,
        translationX = 0f,
        translationY = 0f,
        translationZ = 0f,
        scaleX = 1f,
        scaleY = 1f,
        scaleZ = 1f,
    )
