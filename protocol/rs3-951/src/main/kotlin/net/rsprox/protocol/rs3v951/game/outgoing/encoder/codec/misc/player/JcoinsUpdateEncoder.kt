package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.JcoinsUpdate
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class JcoinsUpdateEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, JcoinsUpdate> {
    override fun encode(
        buffer: JagByteBuf,
        message: JcoinsUpdate,
    ) {
        buffer.p4Alt3(message.jcoins)
    }
}
