package net.rsprox.protocol.v225.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.sound.MidiSongV2
import net.rsprox.protocol.v225.game.outgoing.decoder.prot.GameServerProt

internal class MidiSongV2Encoder : MessageEncoder<GameServerProt, MidiSongV2> {
    override val prot: GameServerProt = GameServerProt.MIDI_SONG_V2

    override fun encode(
        buffer: JagByteBuf,
        message: MidiSongV2,
    ) {
        buffer.p2Alt2(message.fadeOutDelay)
        buffer.p2Alt3(message.fadeOutSpeed)
        buffer.p2Alt1(message.fadeInDelay)
        buffer.p2Alt3(message.id)
        buffer.p2Alt2(message.fadeInSpeed)
    }
}
