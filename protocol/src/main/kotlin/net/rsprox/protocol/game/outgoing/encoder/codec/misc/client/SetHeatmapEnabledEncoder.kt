package net.rsprox.protocol.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.SetHeatmapEnabled

@Consistent
public class SetHeatmapEnabledEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SetHeatmapEnabled> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetHeatmapEnabled,
    ) {
        buffer.pboolean(message.enabled)
    }
}
