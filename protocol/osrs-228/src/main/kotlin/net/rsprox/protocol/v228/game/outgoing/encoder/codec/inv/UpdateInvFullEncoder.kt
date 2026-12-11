package net.rsprox.protocol.v228.game.outgoing.encoder.codec.inv

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvFull
import net.rsprox.protocol.v228.game.outgoing.decoder.prot.GameServerProt

internal class UpdateInvFullEncoder : MessageEncoder<GameServerProt, UpdateInvFull> {
    override val prot: GameServerProt = GameServerProt.UPDATE_INV_FULL

    override fun encode(
        buffer: JagByteBuf,
        message: UpdateInvFull,
    ) {
        buffer.p4(message.combinedId.combinedId)
        buffer.p2(message.inventoryId)
        buffer.p2(message.objs.size)
        for (obj in message.objs) {
            buffer.p2Alt3(obj.id + 1)
            val extended = obj.count !in 0..<0xFF
            buffer.p1Alt1(if (extended) 0xFF else obj.count)
            if (extended) buffer.p4Alt3(obj.count)
        }
    }
}
