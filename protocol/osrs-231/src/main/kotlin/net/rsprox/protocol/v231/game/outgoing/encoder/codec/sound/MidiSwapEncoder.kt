package net.rsprox.protocol.v231.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.sound.MidiSwap
import net.rsprox.protocol.v231.game.outgoing.decoder.prot.GameServerProt

internal class MidiSwapEncoder : MessageEncoder<GameServerProt, MidiSwap> {
    override val prot: GameServerProt = GameServerProt.MIDI_SWAP

    override fun encode(
        buffer: JagByteBuf,
        message: MidiSwap,
    ) {
        buffer.p2Alt2(message.fadeOutDelay)
        buffer.p2Alt3(message.fadeOutSpeed)
        buffer.p2Alt1(message.fadeInDelay)
        buffer.p2Alt1(message.fadeInSpeed)
    }
}
