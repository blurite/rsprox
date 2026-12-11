package net.rsprox.protocol.v237.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.buttons.IfButtonD
import net.rsprox.protocol.v237.game.incoming.decoder.prot.GameClientProt

internal class IfButtonDEncoder : MessageEncoder<GameClientProt, IfButtonD> {
    override val prot: GameClientProt = GameClientProt.IF_BUTTOND

    override fun encode(
        buffer: JagByteBuf,
        message: IfButtonD,
    ) {
        buffer.p2Alt2(message.targetSub)
        buffer.p2Alt2(message.selectedSub)
        buffer.p4Alt2(message.selectedCombinedId)
        buffer.p4Alt2(message.targetCombinedId)
        buffer.p2Alt1(message.selectedObj)
        buffer.p2Alt2(message.targetObj)
    }
}
