package net.rsprox.protocol.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.social.FriendListLoaded

@Consistent
public class FriendListLoadedEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, FriendListLoaded> {
    override fun encode(
        buffer: JagByteBuf,
        message: FriendListLoaded,
    ) {
    }
}
