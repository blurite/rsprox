package net.rsprox.protocol.game.outgoing.decoder.codec.worldentity

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.worldentity.SetActiveWorldV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.session.getWorld
import net.rsprox.protocol.session.setActiveWorld

@Consistent
public class SetActiveWorldV2Decoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<SetActiveWorldV2> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SetActiveWorldV2 {
        var index = buffer.g2s()
        // 237 made toplevel/root world into id 0
        // but because our transcriber handles all revisions, we need it to be a uniform value
        // within logic processing.
        if (index == 0) {
            index = -1
        }
        val activeLevel = buffer.g1()
        session.setActiveWorld(index, activeLevel)
        val world = session.getWorld(index)
        world.level = activeLevel
        return if (index == -1) {
            SetActiveWorldV2(SetActiveWorldV2.RootWorldType(activeLevel))
        } else {
            SetActiveWorldV2(SetActiveWorldV2.DynamicWorldType(index, activeLevel))
        }
    }
}
