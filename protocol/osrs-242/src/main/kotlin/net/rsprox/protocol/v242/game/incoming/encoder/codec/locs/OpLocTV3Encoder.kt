package net.rsprox.protocol.v242.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLocTV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v242.game.incoming.decoder.prot.GameClientProt

internal class OpLocTV3Encoder : MessageEncoder<GameClientProt, OpLocTV3> {
    override val prot: GameClientProt = GameClientProt.OPLOCT_V3

    override fun encode(
        buffer: JagByteBuf,
        message: OpLocTV3,
    ) {
        buffer.p2Alt1(message.x)
        buffer.p4Alt2(message.selectedCombinedId)
        buffer.p2Alt1(message.z)
        buffer.p1(message.controlKey.toInt())
        buffer.p2Alt3(message.selectedObj)
        buffer.p3Alt2(message.id)
        buffer.p2Alt2(message.selectedSub)
    }
}
