package net.rsprox.protocol.v232.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.map.writePlayerInfoInit
import net.rsprox.protocol.game.outgoing.model.map.Reconnect
import net.rsprox.protocol.v232.game.outgoing.decoder.prot.GameServerProt

internal class ReconnectEncoder : MessageEncoder<GameServerProt, Reconnect> {
    override val prot: GameServerProt = GameServerProt.RECONNECT

    override fun encode(
        buffer: JagByteBuf,
        message: Reconnect,
    ) {
        buffer.writePlayerInfoInit(message.playerInfoInitBlock)
    }
}
