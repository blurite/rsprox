package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.MidiSong
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class MidiSongEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, MidiSong> {
    override fun encode(
        buffer: JagByteBuf,
        message: MidiSong,
    ) {
        buffer.p4Alt2(message.id)
        buffer.p1Alt2(message.volume)
    }
}
