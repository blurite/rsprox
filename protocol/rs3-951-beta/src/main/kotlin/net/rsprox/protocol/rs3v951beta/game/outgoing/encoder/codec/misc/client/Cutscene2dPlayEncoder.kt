package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.Cutscene2dPlay
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class Cutscene2dPlayEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, Cutscene2dPlay> {
    override fun encode(
        buffer: JagByteBuf,
        message: Cutscene2dPlay,
    ) {
        buffer.p2Alt2(message.id)
    }
}
