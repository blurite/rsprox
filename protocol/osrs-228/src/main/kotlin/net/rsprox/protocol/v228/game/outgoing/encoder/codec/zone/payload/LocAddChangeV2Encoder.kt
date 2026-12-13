package net.rsprox.protocol.v228.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV2
import net.rsprox.protocol.v228.game.outgoing.decoder.prot.GameServerProt

internal class LocAddChangeV2Encoder : MessageEncoder<GameServerProt, LocAddChangeV2> {
    override val prot: GameServerProt = GameServerProt.LOC_ADD_CHANGE_V2

    override fun encode(
        buffer: JagByteBuf,
        message: LocAddChangeV2,
    ) {
        buffer.p1Alt1(message.coordInZonePacked)
        buffer.p1Alt2(message.opFlags.value)
        buffer.p2Alt2(message.id)
        buffer.p1Alt2(message.locPropertiesPacked)
    }
}
