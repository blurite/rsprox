package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.MidiJingle
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class MidiJingleEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, MidiJingle> {
    override fun encode(
        buffer: JagByteBuf,
        message: MidiJingle,
    ) {
        buffer.p1Alt3(message.volume)
        buffer.p4Alt1(message.song)
    }
}
