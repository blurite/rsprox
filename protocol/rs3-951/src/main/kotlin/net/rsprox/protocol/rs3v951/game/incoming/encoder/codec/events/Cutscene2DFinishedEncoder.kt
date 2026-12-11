package net.rsprox.protocol.rs3v951.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.Cutscene2DFinished
import net.rsprox.protocol.rs3v951.game.incoming.decoder.prot.GameClientProt

internal class Cutscene2DFinishedEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, Cutscene2DFinished> {
    override fun encode(
        buffer: JagByteBuf,
        message: Cutscene2DFinished,
    ) {
        buffer.p1Alt3(message.status)
        buffer.p2Alt2(message.id)
    }
}
