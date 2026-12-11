package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.map.EnvironmentOverride
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class EnvironmentOverrideDecoder : ProxyMessageDecoder<EnvironmentOverride> {
    override val prot: ClientProt = GameServerProt.ENVIRONMENT_OVERRIDE

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): EnvironmentOverride {
        val flags = buffer.g8()
        val fields = mutableListOf<EnvironmentOverride.Field>()
        for (bit in FIELD_READ_ORDER) {
            if (flags and (1L shl bit) == 0L) continue
            fields +=
                when (bit) {
                    SUN_COLOUR,
                    FOG_COLOUR,
                    TONE_MAP_ENABLED,
                    TONE_MAP_OPERATOR,
                    SCATTERING_ENABLED,
                    LIT_FOG_COLOUR,
                    UNLIT_FOG_COLOUR,
                    -> EnvironmentOverride.IntegerValue(bit, buffer.g4())
                    FOG_DEPTH, ENVIRONMENT_MATERIAL_ID -> EnvironmentOverride.WordValue(bit, buffer.g2())
                    SKYBOX_ID -> {
                        val id = buffer.g2()
                        val reserved = List(SKYBOX_RESERVED_BYTES) { buffer.g1() }
                        EnvironmentOverride.WordReserved(bit, id, reserved)
                    }
                    COLOUR_REMAP_0, COLOUR_REMAP_1, COLOUR_REMAP_2 -> {
                        val remapId = buffer.g2()
                        val strength = Float.fromBits(buffer.g4())
                        EnvironmentOverride.WordScalar(bit, remapId, strength)
                    }
                    SUN_POSITION, SCATTERING_TINT, OUT_SCATTERING_AMOUNT, IN_SCATTERING_AMOUNT ->
                        EnvironmentOverride.VectorValue(
                            bit,
                            Float.fromBits(buffer.g4()),
                            Float.fromBits(buffer.g4()),
                            Float.fromBits(buffer.g4()),
                        )
                    else -> EnvironmentOverride.ScalarValue(bit, Float.fromBits(buffer.g4()))
                }
        }
        val duration = buffer.g2()
        return EnvironmentOverride(flags, fields, duration)
    }

    private companion object {
        const val SUN_COLOUR = 0
        const val SUN_POSITION = 4
        const val SUNLIGHT_SHADOW_STRENGTH = 5
        const val FOG_COLOUR = 6
        const val FOG_DEPTH = 7
        const val ENVIRONMENT_MATERIAL_ID = 15
        const val SKYBOX_ID = 16
        const val COLOUR_REMAP_0 = 17
        const val COLOUR_REMAP_1 = 18
        const val COLOUR_REMAP_2 = 19
        const val TONE_MAP_ENABLED = 20
        const val TONE_MAP_OPERATOR = 21
        const val SCATTERING_ENABLED = 27
        const val SCATTERING_TINT = 32
        const val OUT_SCATTERING_AMOUNT = 33
        const val IN_SCATTERING_AMOUNT = 34
        const val LIT_FOG_COLOUR = 43
        const val UNLIT_FOG_COLOUR = 44
        const val SPECULAR_HORIZONTAL_OCCLUSION_SCALE = 45
        const val ENVIRONMENT_MAP_IRRADIANCE_SCALE = 46
        const val LIGHT_PROBE_OVERBRIGHT = 47
        const val SKYBOX_RESERVED_BYTES = 8

        // The two higher lighting flags are read with the lighting fields, before fog.
        val FIELD_READ_ORDER =
            buildList {
                addAll(SUN_COLOUR..SUNLIGHT_SHADOW_STRENGTH)
                add(SPECULAR_HORIZONTAL_OCCLUSION_SCALE)
                add(ENVIRONMENT_MAP_IRRADIANCE_SCALE)
                addAll(FOG_COLOUR..UNLIT_FOG_COLOUR)
                add(LIGHT_PROBE_OVERBRIGHT)
            }
    }
}
