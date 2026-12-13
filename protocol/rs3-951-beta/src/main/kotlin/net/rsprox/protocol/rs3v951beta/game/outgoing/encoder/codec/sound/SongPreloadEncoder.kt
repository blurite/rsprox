package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.SongPreload
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class SongPreloadEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SongPreload> {
    override fun encode(
        buffer: JagByteBuf,
        message: SongPreload,
    ) {
        buffer.p4Alt3(message.id)
    }
}
