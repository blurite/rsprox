package net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.WorldListFetch

@Consistent
public class WorldListFetchEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, WorldListFetch> {
    override fun encode(
        buffer: JagByteBuf,
        message: WorldListFetch,
    ) {
        buffer.p4(message.crc)
    }
}
