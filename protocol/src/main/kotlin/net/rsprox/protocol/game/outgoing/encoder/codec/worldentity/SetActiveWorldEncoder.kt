package net.rsprox.protocol.game.outgoing.encoder.codec.worldentity

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.worldentity.SetActiveWorld

@Consistent
public class SetActiveWorldEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SetActiveWorld> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetActiveWorld,
    ) {
        when (val world = message.worldType) {
            is SetActiveWorld.RootWorldType -> {
                buffer.p1(0)
                buffer.p2(0)
                buffer.p1(world.activeLevel)
            }
            is SetActiveWorld.DynamicWorldType -> {
                buffer.p1(1)
                buffer.p2(world.index)
                buffer.p1(world.activeLevel)
            }
        }
    }
}
