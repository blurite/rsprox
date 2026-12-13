package net.rsprox.protocol.v226.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.sound.MidiSongWithSecondary
import net.rsprox.protocol.v226.game.outgoing.decoder.prot.GameServerProt

internal class MidiSongWithSecondaryEncoder : MessageEncoder<GameServerProt, MidiSongWithSecondary> {
    override val prot: GameServerProt = GameServerProt.MIDI_SONG_WITHSECONDARY

    override fun encode(
        buffer: JagByteBuf,
        message: MidiSongWithSecondary,
    ) {
        buffer.p2Alt3(message.fadeInDelay)
        buffer.p2Alt1(message.fadeOutDelay)
        buffer.p2(message.primaryId)
        buffer.p2Alt1(message.secondaryId)
        buffer.p2Alt2(message.fadeOutSpeed)
        buffer.p2Alt2(message.fadeInSpeed)
    }
}
