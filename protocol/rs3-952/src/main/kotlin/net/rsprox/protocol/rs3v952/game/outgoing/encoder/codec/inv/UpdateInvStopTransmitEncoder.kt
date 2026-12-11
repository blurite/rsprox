package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.inv

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.inv.UpdateInvStopTransmit
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class UpdateInvStopTransmitEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, UpdateInvStopTransmit> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateInvStopTransmit,
    ) {
        buffer.p2Alt1(message.inventoryId)
        buffer.p1(message.flags)
    }
}
