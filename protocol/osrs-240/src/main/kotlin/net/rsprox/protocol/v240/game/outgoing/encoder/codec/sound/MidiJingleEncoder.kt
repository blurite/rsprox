package net.rsprox.protocol.v240.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.sound.MidiJingle
import net.rsprox.protocol.v240.game.outgoing.decoder.prot.GameServerProt

internal class MidiJingleEncoder : MessageEncoder<GameServerProt, MidiJingle> {
    override val prot: GameServerProt = GameServerProt.MIDI_JINGLE

    override fun encode(
        buffer: JagByteBuf,
        message: MidiJingle,
    ) {
        buffer.p2(message.id)
        buffer.p3Alt1(message.lengthInMillis)
    }
}
