package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.map.EnvironmentOverride

@Consistent
public class EnvironmentOverrideEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, EnvironmentOverride> {
    override fun encode(
        buffer: JagByteBuf,
        message: EnvironmentOverride,
    ) {
        buffer.p8(message.flags)
        for (field in message.fields) {
            when (field) {
                is EnvironmentOverride.IntegerValue -> buffer.p4(field.value)
                is EnvironmentOverride.WordValue -> buffer.p2(field.value)
                is EnvironmentOverride.ScalarValue -> buffer.p4(field.value.toRawBits())
                is EnvironmentOverride.VectorValue -> {
                    buffer.p4(field.x.toRawBits())
                    buffer.p4(field.y.toRawBits())
                    buffer.p4(field.z.toRawBits())
                }
                is EnvironmentOverride.WordReserved -> {
                    require(field.reserved.size == SKYBOX_RESERVED_BYTES)
                    buffer.p2(field.value)
                    for (byte in field.reserved) {
                        buffer.p1(byte)
                    }
                }
                is EnvironmentOverride.WordScalar -> {
                    buffer.p2(field.value)
                    buffer.p4(field.scalar.toRawBits())
                }
            }
        }
        buffer.p2(message.duration)
    }

    private companion object {
        const val SKYBOX_RESERVED_BYTES = 8
    }
}
