package net.rsprox.protocol.v235.game.outgoing.encoder.codec.inv

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvStopTransmit
import net.rsprox.protocol.v235.game.outgoing.decoder.prot.GameServerProt

internal class UpdateInvStopTransmitEncoder : MessageEncoder<GameServerProt, UpdateInvStopTransmit> {
    override val prot: GameServerProt = GameServerProt.UPDATE_INV_STOPTRANSMIT

    override fun encode(
        buffer: JagByteBuf,
        message: UpdateInvStopTransmit,
    ) {
        buffer.p2Alt1(message.inventoryId)
    }
}
