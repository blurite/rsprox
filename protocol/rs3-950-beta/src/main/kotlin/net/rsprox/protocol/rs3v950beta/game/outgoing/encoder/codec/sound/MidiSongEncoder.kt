package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.MidiSong
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class MidiSongEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, MidiSong> {
    override fun encode(
        buffer: JagByteBuf,
        message: MidiSong,
    ) {
        buffer.p1Alt3(message.volume)
        buffer.p4Alt2(message.id)
    }
}
