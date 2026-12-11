package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.MidiSong
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class MidiSongEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, MidiSong> {
    override fun encode(
        buffer: JagByteBuf,
        message: MidiSong,
    ) {
        buffer.p4Alt1(message.id)
        buffer.p1(message.volume)
    }
}
