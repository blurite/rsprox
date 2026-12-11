package net.rsprox.protocol.v243.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.locs.OpLocTV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v243.game.incoming.decoder.prot.GameClientProt

internal class OpLocTV3Encoder : MessageEncoder<GameClientProt, OpLocTV3> {
    override val prot: GameClientProt = GameClientProt.OPLOCT_V3

    override fun encode(
        buffer: JagByteBuf,
        message: OpLocTV3,
    ) {
        buffer.p2Alt1(message.z)
        buffer.p4Alt1(message.selectedCombinedId)
        buffer.p2(message.selectedObj)
        buffer.p1Alt2(message.controlKey.toInt())
        buffer.p2Alt3(message.selectedSub)
        buffer.p2Alt1(message.x)
        buffer.p3Alt2(message.id)
    }
}
