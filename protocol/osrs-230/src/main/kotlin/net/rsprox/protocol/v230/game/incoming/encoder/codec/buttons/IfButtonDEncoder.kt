package net.rsprox.protocol.v230.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.buttons.IfButtonD
import net.rsprox.protocol.v230.game.incoming.decoder.prot.GameClientProt

internal class IfButtonDEncoder : MessageEncoder<GameClientProt, IfButtonD> {
    override val prot: GameClientProt = GameClientProt.IF_BUTTOND

    override fun encode(
        buffer: JagByteBuf,
        message: IfButtonD,
    ) {
        buffer.p2Alt1(message.selectedObj)
        buffer.p2Alt1(message.targetObj)
        buffer.p4Alt1(message.selectedCombinedId)
        buffer.p2Alt2(message.targetSub)
        buffer.p2Alt3(message.selectedSub)
        buffer.p4Alt3(message.targetCombinedId)
    }
}
