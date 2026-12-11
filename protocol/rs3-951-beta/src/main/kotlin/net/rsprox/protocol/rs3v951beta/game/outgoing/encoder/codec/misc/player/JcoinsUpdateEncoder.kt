package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.JcoinsUpdate
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class JcoinsUpdateEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, JcoinsUpdate> {
    override fun encode(
        buffer: JagByteBuf,
        message: JcoinsUpdate,
    ) {
        buffer.p4Alt2(message.jcoins)
    }
}
