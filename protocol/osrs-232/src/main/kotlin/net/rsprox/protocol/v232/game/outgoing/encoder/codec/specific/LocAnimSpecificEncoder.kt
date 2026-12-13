package net.rsprox.protocol.v232.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.LocAnimSpecific
import net.rsprox.protocol.v232.game.outgoing.decoder.prot.GameServerProt

internal class LocAnimSpecificEncoder : MessageEncoder<GameServerProt, LocAnimSpecific> {
    override val prot: GameServerProt = GameServerProt.LOC_ANIM_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: LocAnimSpecific,
    ) {
        buffer.p3Alt1(message.coordInBuildArea.packedMedium)
        buffer.p2Alt2(message.id)
        buffer.p1Alt2(message.locPropertiesPacked)
    }
}
