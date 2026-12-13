package net.rsprox.protocol.v223.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.sound.MidiSong
import net.rsprox.protocol.v223.game.outgoing.decoder.prot.GameServerProt

internal class MidiSongEncoder : MessageEncoder<GameServerProt, MidiSong> {
    override val prot: GameServerProt = GameServerProt.MIDI_SONG

    override fun encode(
        buffer: JagByteBuf,
        message: MidiSong,
    ) {
        buffer.p2Alt2(message.id)
    }
}
