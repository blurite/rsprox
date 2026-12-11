package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.cache.writeGameLogArguments
import net.rsprox.protocol.rs3.game.incoming.model.events.GameLogEvent
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

internal class GameLogEventEncoder(
    override val prot: GameClientProt,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<GameClientProt, GameLogEvent> {
    override fun encode(
        buffer: JagByteBuf,
        message: GameLogEvent,
    ) {
        buffer.p2Alt2(message.value16)
        buffer.p2Alt2(message.id)
        buffer.p4(message.script)
        buffer.writeGameLogArguments(checkNotNull(definitions) { "RS3 packet cache is not initialized" }, message)
    }
}
