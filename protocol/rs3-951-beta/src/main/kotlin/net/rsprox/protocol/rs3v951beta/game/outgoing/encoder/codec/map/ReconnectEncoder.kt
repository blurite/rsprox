package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.map.writeInitialPlayerPositions
import net.rsprox.protocol.rs3.game.outgoing.model.map.Reconnect
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class ReconnectEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, Reconnect> {
    override fun encode(
        buffer: JagByteBuf,
        message: Reconnect,
    ) {
        buffer.writeInitialPlayerPositions(message.playerInfoInit)
    }
}
