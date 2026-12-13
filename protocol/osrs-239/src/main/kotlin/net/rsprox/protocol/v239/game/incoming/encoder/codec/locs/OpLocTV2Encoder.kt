package net.rsprox.protocol.v239.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLocTV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v239.game.incoming.decoder.prot.GameClientProt

internal class OpLocTV2Encoder : MessageEncoder<GameClientProt, OpLocTV2> {
    override val prot: GameClientProt = GameClientProt.OPLOCT_V2

    override fun encode(
        buffer: JagByteBuf,
        message: OpLocTV2,
    ) {
        buffer.p1Alt2(message.controlKey.toInt())
        buffer.p2Alt2(message.selectedSub)
        buffer.p2Alt1(message.id)
        buffer.p4Alt1(message.selectedCombinedId)
        buffer.p2Alt3(message.z)
        buffer.p2Alt1(message.x)
        buffer.p2Alt1(message.selectedObj)
    }
}
