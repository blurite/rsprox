package net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.cache.writeClientVariable
import net.rsprox.protocol.rs3.game.incoming.model.misc.client.StoreServerPermVarcs

@Consistent
public class StoreServerPermVarcsEncoder<P : ClientProt>(
    override val prot: P,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<P, StoreServerPermVarcs> {
    override fun encode(
        buffer: JagByteBuf,
        message: StoreServerPermVarcs,
    ) {
        val cache = checkNotNull(definitions) { "RS3 packet cache is not initialized" }
        buffer.p1(message.complete)
        for (variable in message.variables) {
            buffer.writeClientVariable(cache, variable)
        }
    }
}
