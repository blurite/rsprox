package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.MidiSongLocation

internal class MidiSongLocationEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, MidiSongLocation> {
    override fun encode(
        buffer: JagByteBuf,
        message: MidiSongLocation,
    ) {
        buffer.p1Alt3(message.radius)
        buffer.p1Alt3(message.volume)
        buffer.p4(message.id)
        buffer.p1Alt2(message.range)
        buffer.p4Alt2(message.coordinate)
    }
}
