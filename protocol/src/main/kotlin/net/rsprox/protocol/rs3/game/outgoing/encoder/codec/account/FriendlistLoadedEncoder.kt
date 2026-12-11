package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.account.FriendlistLoaded

@Consistent
public class FriendlistLoadedEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, FriendlistLoaded> {
    override fun encode(
        buffer: JagByteBuf,
        message: FriendlistLoaded,
    ) {
        // This packet has no payload.
    }
}
