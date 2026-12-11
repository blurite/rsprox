package net.rsprox.protocol.v223.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.buttons.IfButtonD
import net.rsprox.protocol.v223.game.incoming.decoder.prot.GameClientProt

internal class IfButtonDEncoder : MessageEncoder<GameClientProt, IfButtonD> {
    override val prot: GameClientProt = GameClientProt.IF_BUTTOND

    override fun encode(
        buffer: JagByteBuf,
        message: IfButtonD,
    ) {
        buffer.p2Alt1(message.targetSub)
        buffer.p4Alt2(message.selectedCombinedId)
        buffer.p2Alt3(message.selectedSub)
        buffer.p2Alt2(message.targetObj)
        buffer.p4(message.targetCombinedId)
        buffer.p2Alt1(message.selectedObj)
    }
}
