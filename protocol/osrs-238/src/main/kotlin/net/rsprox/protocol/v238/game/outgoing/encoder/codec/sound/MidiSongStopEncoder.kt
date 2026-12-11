package net.rsprox.protocol.v238.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.sound.MidiSongStop
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt

internal class MidiSongStopEncoder : MessageEncoder<GameServerProt, MidiSongStop> {
    override val prot: GameServerProt = GameServerProt.MIDI_SONG_STOP

    override fun encode(
        buffer: JagByteBuf,
        message: MidiSongStop,
    ) {
        buffer.p2Alt3(message.fadeOutSpeed)
        buffer.p2Alt2(message.fadeOutDelay)
    }
}
