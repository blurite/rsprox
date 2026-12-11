package net.rsprox.protocol.v230.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.LocAnimSpecific
import net.rsprox.protocol.v230.game.outgoing.decoder.prot.GameServerProt

internal class LocAnimSpecificEncoder : MessageEncoder<GameServerProt, LocAnimSpecific> {
    override val prot: GameServerProt = GameServerProt.LOC_ANIM_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: LocAnimSpecific,
    ) {
        buffer.p2Alt1(message.id)
        buffer.p1Alt1(message.locPropertiesPacked)
        buffer.p3Alt1(message.coordInBuildArea.packedMedium)
    }
}
