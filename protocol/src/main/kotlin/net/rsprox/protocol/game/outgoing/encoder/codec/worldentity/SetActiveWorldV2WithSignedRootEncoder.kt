package net.rsprox.protocol.game.outgoing.encoder.codec.worldentity

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.worldentity.SetActiveWorldV2

@Consistent
public class SetActiveWorldV2WithSignedRootEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SetActiveWorldV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetActiveWorldV2,
    ) {
        when (val world = message.worldType) {
            is SetActiveWorldV2.RootWorldType -> {
                buffer.p2(-1)
                buffer.p1(world.activeLevel)
            }
            is SetActiveWorldV2.DynamicWorldType -> {
                buffer.p2(world.index)
                buffer.p1(world.activeLevel)
            }
        }
    }
}
